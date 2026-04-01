package com.socialmedia.dto;

import com.socialmedia.entity.Like;
import java.util.List;

public class LikeFilterResultDTO {

    private int total;
    private List<Like> likes;

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public List<Like> getLikes() {
        return likes;
    }

    public void setLikes(List<Like> likes) {
        this.likes = likes;
    }

}