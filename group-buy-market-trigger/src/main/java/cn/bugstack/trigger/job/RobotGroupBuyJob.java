package cn.bugstack.trigger.job;

import cn.bugstack.domain.activity.adapter.repository.IActivityRepository;
import cn.bugstack.domain.activity.model.entity.MarketProductEntity;
import cn.bugstack.domain.activity.model.entity.TrialBalanceEntity;
import cn.bugstack.domain.activity.model.valobj.DangerTeamVO;
import cn.bugstack.domain.activity.model.valobj.GroupBuyActivityDiscountVO;

import cn.bugstack.domain.activity.service.IIndexGroupBuyMarketService;
import cn.bugstack.domain.trade.model.entity.*;
import cn.bugstack.domain.trade.service.ITradeLockOrderService;
import cn.bugstack.domain.trade.service.ITradeSettlementOrderService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * @description 机器人巡逻任务：自动补齐即将过期且只差1人的拼团
 * @create 2026-04-13
 */
@Slf4j
@Component
public class RobotGroupBuyJob {

    // 1. 注入 Domain 层的仓储接口（负责读 - 查状态）
    @Resource
    private IActivityRepository activityRepository;

    // 2. 注入 Domain 层的服务接口（负责写 - 走核心业务流）
    @Resource
    private IIndexGroupBuyMarketService indexGroupBuyMarketService;
    @Resource
    private ITradeLockOrderService tradeOrderService;
    @Resource
    private ITradeSettlementOrderService tradeSettlementOrderService;

    /**
     * 每分钟执行一次
     */
    @Scheduled(cron = "0 0/1 * * * ?")
    public void execRobotJoin() {
        log.info("🤖 [RobotGroupBuyJob] 机器人巡逻任务开始...");

        try {
            // 1. 通过 Domain 仓储接口，查询需要拯救的濒危拼团
            // 注意：这里假设你封装了一个 DangerTeamVO，里面包含了拼团所必须的这三个字段
            // 如果你只查了 List<String> teamIds，那你得在这里根据 teamId 挨个去查 activityId 和 goodsId
            List<DangerTeamVO> dangerTeams = activityRepository.queryDangerTeamList();

            if (dangerTeams == null || dangerTeams.isEmpty()) {
                log.info("🤖 [RobotGroupBuyJob] 当前没有需要拯救的拼团。");
                return;
            }

            for (DangerTeamVO team : dangerTeams) {
                String teamId = team.getTeamId();
                Long activityId = team.getActivityId();
                String goodsId = team.getGoodsId();

                // ==========================================
                // 步骤 1：伪造机器人身份与全局流水号
                // ==========================================
                String robotUserId = "ROBOT_" + RandomStringUtils.randomNumeric(6);
                String robotOutTradeNo = "R" + RandomStringUtils.randomNumeric(11);
                String source = "s01";
                String channel = "c01";

                log.info("🤖 准备派出机器人 [{}] 拯救拼团 [{}]", robotUserId, teamId);

                // ==========================================
                // 步骤 2：复用【营销试算逻辑】
                // ==========================================
                TrialBalanceEntity trialBalanceEntity = indexGroupBuyMarketService.indexMarketTrial(MarketProductEntity.builder()
                        .userId(robotUserId)
                        .source(source)
                        .channel(channel)
                        .goodsId(goodsId)
                        .activityId(activityId)
                        .build());

                // 校验试算结果（如果机器人被风控拦截，则放弃拯救）
                if (!trialBalanceEntity.getIsVisible() || !trialBalanceEntity.getIsEnable()) {
                    log.warn("🤖 机器人 [{}] 试算未通过，拯救拼团 [{}] 失败", robotUserId, teamId);
                    continue;
                }
                GroupBuyActivityDiscountVO discountVO = trialBalanceEntity.getGroupBuyActivityDiscountVO();

                // 3. 复用【交易锁单逻辑】
// 【必须加】MarketPayOrderEntity marketPayOrderEntity =
                MarketPayOrderEntity marketPayOrderEntity = tradeOrderService.lockMarketPayOrder(
                        UserEntity.builder().userId(robotUserId).build(),
                        PayActivityEntity.builder()
                                .teamId(teamId)
                                .activityId(activityId)
                                .activityName(discountVO.getActivityName())
                                .startTime(discountVO.getStartTime())
                                .endTime(discountVO.getEndTime())
                                .validTime(discountVO.getValidTime())
                                .targetCount(discountVO.getTarget())
                                .build(),
                        PayDiscountEntity.builder()
                                .source(source)
                                .channel(channel)
                                .goodsId(goodsId)
                                .goodsName(trialBalanceEntity.getGoodsName())
                                .originalPrice(trialBalanceEntity.getOriginalPrice())
                                .deductionPrice(trialBalanceEntity.getDeductionPrice())
                                .payPrice(trialBalanceEntity.getPayPrice())
                                .outTradeNo(robotOutTradeNo)
                                .notifyUrl("暂无")
                                .build()
                );

// 现在才能打印
                log.info("交易锁单记录(新):{} marketPayOrderEntity:{}", robotUserId, JSON.toJSONString(marketPayOrderEntity));
                log.info("🤖 机器人 [{}] 锁单完成", robotUserId);

                // ==========================================
                // 步骤 4：复用【交易结算逻辑】(发送MQ回调)
                // ==========================================
                tradeSettlementOrderService.settlementMarketPayOrder(
                        TradePaySuccessEntity.builder()
                                .source(source)
                                .channel(channel)
                                .userId(robotUserId)
                                .outTradeNo(robotOutTradeNo) // 必须与锁单的流水号一致！
                                .outTradeTime(new Date())
                                .build()
                );

                log.info("🤖 机器人 [{}] 结算完成！成功救活拼团 [{}]！", robotUserId, teamId);
            }

        } catch (Exception e) {
            log.error("🤖 [RobotGroupBuyJob] 机器人巡逻任务执行异常", e);
        }
    }


}