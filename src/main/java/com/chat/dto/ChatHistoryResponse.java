package com.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatHistoryResponse {

    private List<ChatMessageResponse> messages;
    private int currentPage;
    private int totalPages;
    private long totalMessages;
    private boolean hasMore;
}
