package com.shouvik.netflix.contentservice.service;

import com.shouvik.netflix.contentservice.dto.MovieRequest;
import com.shouvik.netflix.contentservice.dto.MovieResponse;
import com.shouvik.netflix.contentservice.model.Genre;
import com.shouvik.netflix.contentservice.model.Movie;
import com.shouvik.netflix.contentservice.model.VideoStatus;
import com.shouvik.netflix.contentservice.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContentServiceImpl implements ContentService {

    private final MovieRepository movieRepository;

    private ModelMapper modelMapper;

    /*
    * Add a new movie to the catalog
    * Video is not uploaded yet at this stage
    * */
    @Override
    public MovieResponse addMovie(MovieRequest movieRequest) {
        log.info("Adding new movie: {}", movieRequest.getTitle());

        Movie movie = modelMapper.map(movieRequest, Movie.class);
        movie.setVideoStatus(VideoStatus.PENDING);

        Movie savedMovie = movieRepository.save(movie);
        log.info("Movie added with id: {}", savedMovie.getId());
        return modelMapper.map(savedMovie, MovieResponse.class);
    }

    /*
     * Get all movies in the catalog
     * */
    @Override
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll()
                .stream()
                .map(movie -> modelMapper.map(movie, MovieResponse.class))
                .toList();
    }

    /*
     * Get movie by id
     * */
    @Override
    public MovieResponse getMovieById(String movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found: " + movieId));

        return modelMapper.map(movie, MovieResponse.class);
    }

    /*
     * Get movie by genre
     * */
    @Override
    public List<MovieResponse> getMoviesByGenre(Genre genre) {
        return movieRepository.findByGenre(genre)
                .stream()
                .map(movie -> modelMapper.map(movie, MovieResponse.class))
                .toList();
    }

    /*
     * Search movies by title
     * */
    @Override
    public List<MovieResponse> searchMovies(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(movie -> modelMapper.map(movie, MovieResponse.class))
                .toList();
    }

    @Override
    public void updateVideoKey(String movieId, String videoKey) {
        log.info("Updating video key for movie: {}", movieId);

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found: " + movieId));

        movie.setVideoKey(videoKey);
        movie.setVideoStatus(VideoStatus.UPLOADED);

        movieRepository.save(movie);
    }

    @Override
    public void updateHlsUrl(String movieId, String hlsUrl) {
        log.info("Updating HLS URL for movie: {}", movieId);

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found: " + movieId));

        movie.setHlsUrl(hlsUrl);
        movie.setVideoStatus(VideoStatus.READY);

        movieRepository.save(movie);
        log.info("Movie {} is now ready for streaming", movieId);
    }

}
