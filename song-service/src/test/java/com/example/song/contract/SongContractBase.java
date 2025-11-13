package com.example.song.contract;

import com.example.song.controller.SongController;
import com.example.song.dto.SongDto;
import com.example.song.response.DeleteSongResponse;
import com.example.song.service.MetadataService;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;

public abstract class SongContractBase {

    protected MetadataService metadataService;

    @BeforeEach
    void setup() {
        metadataService = Mockito.mock(MetadataService.class);
        SongController controller = new SongController(metadataService);
        RestAssuredMockMvc.standaloneSetup(controller);

        Mockito.when(metadataService.createMetadata(Mockito.any(SongDto.class))).thenReturn(1L);
        Mockito.when(metadataService.getMetadata(1L)).thenReturn(
                SongDto.builder()
                        .id(1L)
                        .name("name")
                        .artist("artist")
                        .album("album")
                        .duration("02:03")
                        .year("2020")
                        .build()
        );
        Mockito.when(metadataService.delete("1,2,3")).thenReturn(new DeleteSongResponse(java.util.List.of(1L, 2L, 3L)));
    }
}


