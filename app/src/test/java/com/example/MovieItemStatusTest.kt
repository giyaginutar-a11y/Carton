package com.example

import com.example.data.model.MovieItem
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieItemStatusTest {
    @Test
    fun inProductionIsComingSoon() {
        assertTrue(MovieItem(status = "In Production").isUpcomingOrComingSoon)
    }

    @Test
    fun releasedMovieIsNotComingSoon() {
        assertFalse(MovieItem(status = "Released").isUpcomingOrComingSoon)
    }
}