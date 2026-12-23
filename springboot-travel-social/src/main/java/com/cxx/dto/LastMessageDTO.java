package com.cxx.dto;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("聊天记录实体类")
public class LastMessageDTO {
    private Long from;
    private List<Long> toIds;
}
