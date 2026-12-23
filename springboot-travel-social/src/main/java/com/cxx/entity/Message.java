package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("聊天记录实体类")
public class Message implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String messageId;
    private String type;
    private String senderId;
    private String receiverId;
    private Timestamp timestamp;
    private String payload;
}
