package org.example.ketris.core

import kotlin.random.Random

/**
 * 7-bag randomizer for Tetris piece generation.
 * Ensures fair distribution by guaranteeing each piece type appears exactly once
 * in every set of 7 pieces before any piece can repeat.
 */
open class PieceGenerator(private val random: Random = Random.Default) {
    
    private var currentBag = mutableListOf<TetrominoType>()
    private var nextBag = mutableListOf<TetrominoType>()
    
    init {
        // Initialize with two bags to ensure we always have pieces available
        refillBag(currentBag)
        refillBag(nextBag)
    }
    
    /**
     * Get the next piece from the generator.
     * Automatically manages bag refilling when needed.
     */
    open fun nextPiece(): TetrominoType {
        if (currentBag.isEmpty()) {
            // Move next bag to current and generate a new next bag
            currentBag.addAll(nextBag)
            nextBag.clear()
            refillBag(nextBag)
        }
        
        return currentBag.removeAt(random.nextInt(currentBag.size))
    }
    
    /**
     * Peek at the next N pieces without consuming them.
     * Useful for showing the next queue in the UI.
     * 
     * @param count Number of pieces to peek at (default 5)
     * @return List of upcoming piece types
     */
    open fun peekNext(count: Int = 5): List<TetrominoType> {
        val result = mutableListOf<TetrominoType>()
        val tempCurrentBag = currentBag.toMutableList()
        val tempNextBag = nextBag.toMutableList()
        val tempRandom = Random(random.nextLong()) // Create a copy for peeking
        
        repeat(count) {
            if (tempCurrentBag.isEmpty()) {
                tempCurrentBag.addAll(tempNextBag)
                tempNextBag.clear()
                refillBag(tempNextBag, tempRandom)
            }
            
            if (tempCurrentBag.isNotEmpty()) {
                val index = tempRandom.nextInt(tempCurrentBag.size)
                result.add(tempCurrentBag.removeAt(index))
            }
        }
        
        return result
    }
    
    /**
     * Get the current state of the generator for debugging or serialization.
     */
    fun getState(): GeneratorState {
        return GeneratorState(
            currentBag = currentBag.toList(),
            nextBag = nextBag.toList()
        )
    }
    
    /**
     * Restore the generator to a specific state.
     * Useful for loading saved games or testing.
     */
    fun setState(state: GeneratorState) {
        currentBag.clear()
        currentBag.addAll(state.currentBag)
        nextBag.clear()
        nextBag.addAll(state.nextBag)
    }
    
    /**
     * Reset the generator with fresh bags.
     */
    open fun reset() {
        currentBag.clear()
        nextBag.clear()
        refillBag(currentBag)
        refillBag(nextBag)
    }
    
    /**
     * Fill a bag with all 7 piece types in random order.
     */
    private fun refillBag(bag: MutableList<TetrominoType>, rng: Random = random) {
        bag.clear()
        bag.addAll(TetrominoType.values())
        bag.shuffle(rng)
    }
    
    /**
     * Data class representing the internal state of the generator.
     */
    data class GeneratorState(
        val currentBag: List<TetrominoType>,
        val nextBag: List<TetrominoType>
    )
    
    companion object {
        /**
         * Create a generator with a specific seed for deterministic behavior.
         * Useful for testing and replays.
         */
        fun withSeed(seed: Long): PieceGenerator {
            return PieceGenerator(Random(seed))
        }
        
        /**
         * Create a generator that produces pieces in a specific sequence.
         * Useful for testing specific scenarios.
         */
        fun withSequence(sequence: List<TetrominoType>): PieceGenerator {
            return TestPieceGenerator(sequence)
        }
    }
}

/**
 * Test implementation that returns pieces in a predetermined sequence.
 * Useful for unit testing and debugging specific game scenarios.
 */
private class TestPieceGenerator(private val sequence: List<TetrominoType>) : PieceGenerator() {
    private var index = 0
    
    override fun nextPiece(): TetrominoType {
        if (sequence.isEmpty()) {
            throw IllegalStateException("Test sequence is empty")
        }
        val piece = sequence[index % sequence.size]
        index++
        return piece
    }
    
    override fun peekNext(count: Int): List<TetrominoType> {
        if (sequence.isEmpty()) return emptyList()
        
        return (0 until count).map { offset ->
            sequence[(index + offset) % sequence.size]
        }
    }
    
    override fun reset() {
        index = 0
    }
}