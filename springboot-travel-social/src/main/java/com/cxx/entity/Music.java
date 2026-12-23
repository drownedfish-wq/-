package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Music {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String songName;
    private String singerName;
    private String img;
    private String url;
}
