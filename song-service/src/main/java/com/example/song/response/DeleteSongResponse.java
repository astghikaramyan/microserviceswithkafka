package com.example.song.response;

import java.util.List;

/**
 * @author jabkevich
 */
public record DeleteSongResponse(
        List<Long> ids
) {}
