package com.project.FoSquare.service;

import com.project.FoSquare.domain.Recommend;
import com.project.FoSquare.repository.RecommendRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RecommendService {
    RecommendRepository recommendRepository;

    @Autowired
    public RecommendService(RecommendRepository recommendRepository) {
        this.recommendRepository = recommendRepository;
    }

    public void recommendPostService(Recommend recommend){
        recommendRepository.save(recommend);
    }

    public Recommend findRecommendService(int uid){
        Optional<Recommend> foundRecommend = recommendRepository.findById(uid);
        if(foundRecommend.isPresent()){
            Recommend recommend = foundRecommend.get();
            return recommend;
        }
        return null;
    }

    public void deleteRecommendPostService(Recommend recommend){
        recommendRepository.delete(recommend);
    }

    public boolean recommendedService(String postName, int postNum, int userUid) {
        Optional<Recommend> existingRecommend = recommendRepository.findByPostNameAndPostNumAndUserUid(postName, postNum, userUid);
        return existingRecommend.isPresent();
    }
}
