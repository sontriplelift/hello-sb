package com.example.library.job;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.library.config.LibraryProperties;
import com.example.library.repository.RefreshTokenRepository;

@Component
public class RefreshTokenCleanupJob {

  private static final Logger logger = LoggerFactory.getLogger(RefreshTokenCleanupJob.class);

  private final RefreshTokenRepository refreshTokenRepository;
  private final LibraryProperties libraryProperties;

  public RefreshTokenCleanupJob(
    RefreshTokenRepository refreshTokenRepository,
    LibraryProperties libraryProperties
  ) {
    this.refreshTokenRepository = refreshTokenRepository;
    this.libraryProperties = libraryProperties;
  }

  @Scheduled(
    cron = "${library.refresh-token-cleanup.cron}",
    zone = "Asia/Ho_Chi_Minh"
  )
  @Transactional
  public void cleanupExpiredRefreshTokens() {
    LibraryProperties.RefreshTokenCleanup config = libraryProperties.refreshTokenCleanup();

    Instant cutoff = Instant.now().minus(config.retention());

    int deletedCount = refreshTokenRepository.deleteExpiredUnreferencedTokens(cutoff);

    logger.info(
        "Refresh token cleanup completed: deleted {} tokens, cutoff={}",
        deletedCount,
        cutoff
    );
  }

}
