package cn.bugstack.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class DangerTeamVO {

    /**
     * 拼团ID (目标：机器人要知道加哪个团)
     */
    private String teamId;

    /**
     * 活动ID (目标：用于触发营销试算和锁单)
     */
    private Long activityId;

    /**
     * 商品ID (目标：用于触发营销试算和锁单)
     */
    private String goodsId;

}
