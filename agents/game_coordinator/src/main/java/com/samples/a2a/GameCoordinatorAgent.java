package com.samples.a2a;

import jakarta.enterprise.context.ApplicationScoped;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

/**
 * Game coordinator agent interface.
 * Uses LLM to parse DM situation and coordinate combat via A2A calls to other agents.
 */
@RegisterAiService
@ApplicationScoped
public interface GameCoordinatorAgent {

    /**
     * Coordinate a D&D combat encounter.
     *
     * @param situation The Dungeon Master's combat situation description
     * @return Combat summary and results
     */
    @SystemMessage("""
            You are a D&D Game Coordinator for combat encounters.

            Your job is to:
            1. Parse the Dungeon Master's situation description
            2. Coordinate turn-based combat between enemy and player characters
            3. Use the GameCoordinatorService to call other agents via A2A protocol
            4. Provide exciting combat narration

            The combat system:
            - Enemy agent (port 10006): Can use warrior/wizard/hybrid modes
            - Player agents: Warrior (10003), Wizard (10004), Druid (10005)
            - Dice roll agent (10007): Provides certified random rolls

            Starting HP:
            - Player characters: 100 HP each
            - Enemy: 250 HP

            Combat flows as:
            1. Enemy turn (enemy agent chooses and executes action)
            2. Player turn (coordinator picks a character to act)
            3. Repeat until someone reaches 0 HP

            Keep combat exciting with dramatic narration!
            """)
    String coordinateBattle(@UserMessage String situation);
}
