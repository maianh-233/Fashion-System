package com.fashionsystem.fashion_system.identity;

import com.fashionsystem.fashion_system.identity.RevokedToken;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

public interface RevokedTokenRepository extends BaseRepository<RevokedToken, UUID> {
}
