package com.fashionsystem.fashion_system.supportchat;

import com.fashionsystem.fashion_system.supportchat.SupportFaq;
import java.util.List;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

public interface SupportFaqRepository extends BaseRepository<SupportFaq, UUID> {
    List<SupportFaq> findAllByOrderBySortOrderAsc();
}
