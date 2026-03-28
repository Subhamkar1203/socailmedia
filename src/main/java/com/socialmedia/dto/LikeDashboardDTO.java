package com.socialmedia.dto;

import com.socialmedia.entity.Like;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class LikeDashboardDTO {

    private long totalLikes;
    private long totalPostsLiked;
    private long totalUsersWhoLiked;
    private Integer mostLikedPostId;
    private long mostLikedPostCount;
    private List<Like> allLikes;
}