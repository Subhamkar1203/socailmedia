package com.socialmedia.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FeedResponseDTO {

     private Integer userId;

    private String friendsSummary; 

    private List<FeedItemDTO> feedItems;
}