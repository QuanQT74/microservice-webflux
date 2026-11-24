package com.dongquan.profileservice.event;

import com.dongquan.commonservice.utils.Constant;
import com.dongquan.profileservice.model.ProfileDTO;
import com.dongquan.profileservice.service.ProfileService;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;
import reactor.kafka.receiver.ReceiverRecord;
import reactor.kafka.sender.KafkaSender;

import java.util.Collections;

@Service
@Slf4j
public class EventConsumer {
    Gson gson = new Gson();

    @Autowired
    EventProducer eventProducer;

    @Autowired
    ProfileService profileService;


    public EventConsumer(ReceiverOptions<String,String> receiverOptions){
        KafkaReceiver.create(receiverOptions.subscription(Collections.singleton(Constant.PROFILE_ONBOARDED_TOPIC)))
                .receive().subscribe(this::profileOnboarded);
    }

    public void profileOnboarded(ReceiverRecord<String,String> receiverRecord){
        log.info("Profile Onboarded event");
        ProfileDTO profileDTO = gson.fromJson(receiverRecord.value(),ProfileDTO.class);
        profileService.updateStatusProfile(profileDTO).subscribe();
    }
}
