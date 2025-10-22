package com.razorquake.ai_service.service;

import com.razorquake.ai_service.model.Activity;
import com.razorquake.ai_service.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {

    private final ActivityAIService aiService;
    private final RecommendationRepository repository;

    @RabbitListener(queues = "activity.queue")
    public void processActivity(Activity activity){

        log.info("{} message received: {}", Activity.class.getSimpleName(), activity);
        repository.save(aiService.generateRecommendation(activity));
    }
}
