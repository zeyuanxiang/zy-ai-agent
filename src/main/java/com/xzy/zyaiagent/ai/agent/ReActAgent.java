package com.xzy.zyaiagent.ai.agent;

/**
 * ReAct（Reason And Acting）模式的代理抽象类
 * 实现了思考-行动的循环模式
 */
public abstract class  ReActAgent extends BaseAgent{

    /**
     * 处理当前状态并决定下一步行动
     * @return 是否需要执行下一步 true 需要 false 不需要
     */
    public abstract boolean think();

    /**
     * 执行决定的行动
     * @return
     */
    public abstract String act();

    @Override
    public String step() {
        try {
            boolean thinkFlag = this.think();

            if(!thinkFlag){
                return "思考完成 无需行动";
            }
            return this.act();
        } catch (Exception e) {
            e.printStackTrace();
            return "步骤执行失败:"+e.getMessage();
        }
    }
}
