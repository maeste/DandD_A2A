# ruff: noqa: E501
# pylint: disable=logging-fstring-interpolation
import asyncio
import json
import logging
import os
import uuid

from typing import Any

import httpx

# Configure logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
    datefmt='%Y-%m-%d %H:%M:%S'
)
logger = logging.getLogger(__name__)

from a2a.client import A2ACardResolver
from a2a.types import (
    AgentCard,
    MessageSendParams,
    Part,
    SendMessageRequest,
    SendMessageResponse,
    SendMessageSuccessResponse,
    Task,
)
from remote_agent_connection import (
    RemoteAgentConnections,
    TaskUpdateCallback,
)
from dotenv import load_dotenv
from google.adk import Agent
from google.adk.agents.callback_context import CallbackContext
from google.adk.agents.readonly_context import ReadonlyContext
from google.adk.tools.tool_context import ToolContext


load_dotenv()


def convert_part(part: Part, tool_context: ToolContext):
    """Convert a part to text. Only text parts are supported."""
    if part.type == 'text':
        return part.text

    return f'Unknown type: {part.type}'


def convert_parts(parts: list[Part], tool_context: ToolContext):
    """Convert parts to text."""
    rval = []
    for p in parts:
        rval.append(convert_part(p, tool_context))
    return rval


def create_send_message_payload(
    text: str, task_id: str | None = None, context_id: str | None = None
) -> dict[str, Any]:
    """Helper function to create the payload for sending a task."""
    payload: dict[str, Any] = {
        'message': {
            'role': 'user',
            'parts': [{'type': 'text', 'text': text}],
            'messageId': uuid.uuid4().hex,
        },
    }

    if task_id:
        payload['message']['taskId'] = task_id

    if context_id:
        payload['message']['contextId'] = context_id
    return payload


class CoordinatorAgent:
    """The Coordinator agent.

    This is the agent responsible for sending tasks to agents.
    """

    def __init__(
        self,
        task_callback: TaskUpdateCallback | None = None,
    ):
        self.task_callback = task_callback
        self.remote_agent_connections: dict[str, RemoteAgentConnections] = {}
        self.cards: dict[str, AgentCard] = {}
        self.agents: str = ''

    async def _async_init_components(
        self, remote_agent_addresses: list[str]
    ) -> None:
        """Asynchronous part of initialization."""
        logger.info("=" * 80)
        logger.info("INITIALIZING GAME COORDINATOR")
        logger.info("=" * 80)
        # Use a single httpx.AsyncClient for all card resolutions for efficiency
        async with httpx.AsyncClient(timeout=30) as client:
            for address in remote_agent_addresses:
                logger.info(f"Connecting to agent at: {address}")
                card_resolver = A2ACardResolver(
                    client, address
                )  # Constructor is sync
                try:
                    card = (
                        await card_resolver.get_agent_card()
                    )  # get_agent_card is async

                    remote_connection = RemoteAgentConnections(
                        agent_card=card, agent_url=address
                    )
                    self.remote_agent_connections[card.name] = remote_connection
                    self.cards[card.name] = card
                    logger.info(f"  ✅ Connected to: {card.name} ({address})")
                except httpx.ConnectError as e:
                    logger.error(
                        f'  ❌ Connection failed for {address}: {e}'
                    )
                except Exception as e:  # Catch other potential errors
                    logger.error(
                        f'  ❌ Failed to initialize {address}: {e}'
                    )

        # Populate self.agents using the logic from original __init__ (via list_remote_agents)
        agent_info = []
        for agent_detail_dict in self.list_remote_agents():
            agent_info.append(json.dumps(agent_detail_dict))
        self.agents = '\n'.join(agent_info)
        logger.info(f"Available agents: {len(self.cards)}")
        logger.info("=" * 80)

    @classmethod
    async def create(
        cls,
        remote_agent_addresses: list[str],
        task_callback: TaskUpdateCallback | None = None,
    ) -> 'CoordinatorAgent':
        """Create and asynchronously initialize an instance of the CoordinatorAgent."""
        instance = cls(task_callback)
        await instance._async_init_components(remote_agent_addresses)
        return instance

    def create_agent(self) -> Agent:
        """Create an instance of the CoordinatorAgent."""
        model_id = 'gemini-2.5-flash'
        print(f'Using hardcoded model: {model_id}')
        return Agent(
            model=model_id,
            name='Routing_agent',
            instruction=self.root_instruction,
            before_model_callback=self.before_model_callback,
            description=(
                'This coordinator agent orchestrates the content planning and content writing agents'
            ),
            tools=[
                self.send_message,
            ],
        )

    def root_instruction(self, context: ReadonlyContext) -> str:
        """Generate the root instruction for the CoordinatorAgent."""
        state = context.state
        game_state = state.get('game_state', {})

        return f"""
        **Role:** You are the D&D Game Coordinator. You orchestrate combat between player characters and enemies.

        **Current Game State:**
        - Warrior HP: {game_state.get('warrior_hp', 100)}
        - Wizard HP: {game_state.get('wizard_hp', 100)}
        - Druid HP: {game_state.get('druid_hp', 100)}
        - Enemy HP: {game_state.get('enemy_hp', 250)}
        - Turn Number: {game_state.get('turn_number', 0)}
        - Current Phase: {game_state.get('phase', 'awaiting_dm_situation')}

        **Combat Flow:**
        1. When user (Dungeon Master) describes a combat situation, acknowledge and prepare for turn-based combat
        2. For each turn, alternate between enemy and player actions:
           - Enemy Turn: Send message to enemy agent with current situation
           - Player Turn: Select alive player character and send message to that character agent
        3. When an agent returns INPUT_REQUIRED status, ask the user for dice roll results
        4. Continue the conversation with that agent using the dice values provided by the user
        5. After receiving combat results, update HP values and proceed to next turn
        6. Combat ends when enemy HP ≤ 0 (victory) or all player HP ≤ 0 (defeat)

        **Core Directives:**
        * Use `send_message` to communicate with character agents
        * Track combat state (HP, turn number, current phase)
        * When agent needs dice roll (INPUT_REQUIRED), immediately ask user: "Agent needs dice roll. Please provide: dice value (1-20)"
        * Present all agent responses transparently to the user
        * Maintain narrative flow - describe what's happening each turn
        * Ask user if they want to continue after each turn completes

        **Available Agents:**
{self.agents}
                """

    def check_active_agent(self, context: ReadonlyContext):
        state = context.state
        if (
            'session_id' in state
            and 'session_active' in state
            and state['session_active']
            and 'active_agent' in state
        ):
            return {'active_agent': f'{state["active_agent"]}'}
        return {'active_agent': 'None'}

    def before_model_callback(
        self, callback_context: CallbackContext, llm_request
    ):
        state = callback_context.state
        if 'session_active' not in state or not state['session_active']:
            if 'session_id' not in state:
                state['session_id'] = str(uuid.uuid4())
            state['session_active'] = True

    def list_remote_agents(self):
        """List the available remote agents you can use to delegate the task."""
        if not self.cards:
            return []

        remote_agent_info = []
        for card in self.cards.values():
            print(f'Found agent card: {card.model_dump(exclude_none=True)}')
            print('=' * 100)
            remote_agent_info.append(
                {'name': card.name, 'description': card.description}
            )
        return remote_agent_info

    async def send_message(
        self, agent_name: str, task: str, tool_context: ToolContext
    ):
        """Sends a task to remote agent.

        This will send a message to the remote agent named agent_name.
        If there's a pending task for this agent in the state (from INPUT_REQUIRED),
        it will continue that conversation using the stored task_id.

        Args:
            agent_name: The name of the agent to send the task to.
            task: The comprehensive conversation context summary
                and goal to be achieved regarding user inquiry.
            tool_context: The tool context this method runs in.

        Yields:
            A dictionary of JSON data.
        """
        state = tool_context.state

        # Check if we're continuing a previous conversation (INPUT_REQUIRED flow)
        task_id = None
        if 'pending_task' in state:
            pending = state['pending_task']
            if pending.get('agent_name') == agent_name:
                task_id = pending.get('task_id')
                logger.info(f"  → Continuing previous conversation with task_id: {task_id}")
                # Clear pending task after retrieving
                del state['pending_task']

        logger.info("=" * 80)
        logger.info(f"SEND_MESSAGE called")
        logger.info(f"  → Agent: {agent_name}")
        logger.info(f"  → Task ID: {task_id if task_id else 'NEW TASK'}")
        logger.info(f"  → Task: {task[:100]}{'...' if len(task) > 100 else ''}")

        if agent_name not in self.remote_agent_connections:
            logger.error(f"  ❌ Agent not found: {agent_name}")
            logger.error(f"  Available agents: {list(self.remote_agent_connections.keys())}")
            raise ValueError(f'Agent {agent_name} not found')

        state['active_agent'] = agent_name
        client = self.remote_agent_connections[agent_name]

        if not client:
            logger.error(f"  ❌ Client not available for {agent_name}")
            raise ValueError(f'Client not available for {agent_name}')

        if 'context_id' in state:
            context_id = state['context_id']
        else:
            context_id = str(uuid.uuid4())

        message_id = ''
        metadata = {}
        if 'input_message_metadata' in state:
            metadata.update(**state['input_message_metadata'])
            if 'message_id' in state['input_message_metadata']:
                message_id = state['input_message_metadata']['message_id']
        if not message_id:
            message_id = str(uuid.uuid4())

        payload = {
            'message': {
                'role': 'user',
                'parts': [
                    {'type': 'text', 'text': task}
                ],  # Use the 'task' argument here
                'messageId': message_id,
            },
        }

        # Include task_id if continuing a conversation
        if task_id:
            payload['message']['taskId'] = task_id

        if context_id:
            payload['message']['contextId'] = context_id

        message_request = SendMessageRequest(
            id=message_id, params=MessageSendParams.model_validate(payload)
        )

        logger.info(f"  → Sending A2A message...")
        logger.info(f"  → Message ID: {message_id}")
        logger.info(f"  → Context ID: {context_id if context_id else 'N/A'}")

        send_response: SendMessageResponse = await client.send_message(
            message_request=message_request
        )

        logger.info(f"  ← Received A2A response")
        logger.debug(f"Full response: {send_response.model_dump_json(exclude_none=True, indent=2)}")

        if not isinstance(send_response.root, SendMessageSuccessResponse):
            logger.error('  ❌ Non-success response from agent')
            return {'error': 'Non-success response from agent'}

        if not isinstance(send_response.root.result, Task):
            logger.error('  ❌ Non-task response from agent')
            return {'error': 'Non-task response from agent'}

        task_result = send_response.root.result

        logger.info(f"  → Task ID: {task_result.id}")
        logger.info(f"  → Task Status: {task_result.status.state if task_result.status else 'N/A'}")

        # Check if agent needs input (INPUT_REQUIRED status)
        if task_result.status and task_result.status.state == 'INPUT_REQUIRED':
            logger.info(f"  🎲 INPUT_REQUIRED detected!")
            logger.info(f"  → Storing task_id for continuation: {task_result.id}")

            # Store task info for continuing the conversation
            state['pending_task'] = {
                'agent_name': agent_name,
                'task_id': task_result.id,
                'context_id': context_id,
            }

            artifact_count = len(task_result.artifacts) if task_result.artifacts else 0
            logger.info(f"  → Artifacts: {artifact_count}")

            return {
                'status': 'INPUT_REQUIRED',
                'task_id': task_result.id,
                'message': 'Agent needs dice roll input',
                'artifacts': task_result.artifacts if task_result.artifacts else [],
            }

        # Task completed successfully
        logger.info(f"  ✅ Task COMPLETED")
        artifact_count = len(task_result.artifacts) if task_result.artifacts else 0
        logger.info(f"  → Artifacts: {artifact_count}")
        logger.info("=" * 80)

        return {
            'status': 'COMPLETED',
            'task_id': task_result.id,
            'artifacts': task_result.artifacts if task_result.artifacts else [],
        }


def _get_initialized_coordinator_agent_sync() -> Agent:
    """Synchronously creates and initializes the CoordinatorAgent."""

    async def _async_main() -> Agent:
        coordinator_agent_instance = await CoordinatorAgent.create(
            remote_agent_addresses=[
                os.getenv('WARRIOR_AGENT_URL', 'http://localhost:10003'),
                os.getenv('WIZARD_AGENT_URL', 'http://localhost:10004'),
                os.getenv('DRUID_AGENT_URL', 'http://localhost:10005'),
                os.getenv('ENEMY_AGENT_URL', 'http://localhost:10006'),
                os.getenv('DICE_ROLL_AGENT_URL', 'http://localhost:10007'),
            ]
        )
        return coordinator_agent_instance.create_agent()

    try:
        return asyncio.run(_async_main())
    except RuntimeError as e:
        if 'asyncio.run() cannot be called from a running event loop' in str(e):
            print(
                f'Warning: Could not initialize CoordinatorAgent with asyncio.run(): {e}. '
                'This can happen if an event loop is already running (e.g., in Jupyter). '
                'Consider initializing CoordinatorAgent within an async function in your application.'
            )
        raise


root_agent = _get_initialized_coordinator_agent_sync()
