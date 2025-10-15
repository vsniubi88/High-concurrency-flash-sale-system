package com.seckill.config;

import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class SentinelConfig {

    @PostConstruct
    public void initFlowRules() {
        List<FlowRule> rules = new ArrayList<>();
        
        // 创建限流规则
        FlowRule rule = new FlowRule();
        rule.setResource("/seckill");  // 资源名称为接口路径
        rule.setGrade(RuleConstant.FLOW_GRADE_QPS); // 限流类型为QPS
        rule.setCount(500);  // QPS阈值为500
        
        rules.add(rule);
        FlowRuleManager.loadRules(rules);
    }
}