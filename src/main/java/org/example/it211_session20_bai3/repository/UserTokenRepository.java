package org.example.it211_session20_bai3.repository;

import org.example.it211_session20_bai3.model.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshToken(String refreshToken);
    Optional<UserToken> findByAccessToken(String accessToken);

    @Query("select t from UserToken t inner join AppUser u on t.user.id = u.id where u.id = :userId and (t.isExpired = false or t.isRevoked = false)")
    List<UserToken> findAllValidTokensByUser(@Param("userId") Long userId);
}