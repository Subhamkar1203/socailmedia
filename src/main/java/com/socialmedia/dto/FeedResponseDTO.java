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

    private int totalPosts;

    private boolean hasMore;

    private List<FeedItemDTO> feedItems;
}