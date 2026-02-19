package com.vogue.vogueatelier.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vogue.vogueatelier.model.User;
import com.vogue.vogueatelier.model.UserSubscription;

public interface UserSubscriptionRepository
        extends JpaRepository<UserSubscription, Long> 
{
	 UserSubscription findTopByUserOrderByStartDateDesc(User user);
}
