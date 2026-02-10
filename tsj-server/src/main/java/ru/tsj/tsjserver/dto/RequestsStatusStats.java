package ru.tsj.tsjserver.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestsStatusStats {
    private long NEW;
    private long IN_PROGRESS;
    private long DONE;
    private long CANCELED;
}
