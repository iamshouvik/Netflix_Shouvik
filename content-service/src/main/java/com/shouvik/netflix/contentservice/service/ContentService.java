package com.shouvik.netflix.contentservice.service;

import com.shouvik.netflix.contentservice.dto.MovieRequest;
import com.shouvik.netflix.contentservice.dto.MovieResponse;
import com.shouvik.netflix.contentservice.model.Genre;

import java.util.List;

public interface ContentService {

    public MovieResponse addMovie(MovieRequest movieRequest);

    public List<MovieResponse> getAllMovies();

    public MovieResponse getMovieById(String movieId);

    public List<MovieResponse> getMoviesByGenre(Genre genre);

    public List<MovieResponse> searchMovies(String title);

    public void updateVideoKey(String movieId, String videoKey);

    public void updateHlsUrl(String movieId, String hlsUrl);
}
