package com.cxx.dto;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("景点搜索实体类")
public class AttractionsDTO {
    private List<String> city;
    private String keywords;
}
