package com.hmdp.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "滚动分页结果")
public class ScrollResult {
    @ApiModelProperty("数据列表")
    private List<?> list;
    @ApiModelProperty("本次查询的最小时间戳")
    private Long minTime;
    @ApiModelProperty("偏移量")
    private Integer offset;
}
