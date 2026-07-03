package com.jobguard.app.analyzer

import com.jobguard.app.model.*

/**
 * 本地 AI 多视角分析引擎
 *
 * 内置三个不同风格的 AI "分析师"，每个从不同角度分析岗位：
 * - 🔮 智析·安哨（安全卫士）：专注欺诈检测，严格模式
 * - 🌊 智析·职导（职业顾问）：专注职业发展，机会导向
 * - 🧠 智析·综合（风险评估）：全面平衡，客观中立
 *
 * 无需联网，无需 API Key，即刻使用！
 */
object LocalAiAnalyzer {

    data class AiAnalyst(
        val id: Int,
        val name: String,
        val icon: String,
        val title: String,
        val description: String
    )

    /** 三个内置 AI 分析师 */
    val ANALYSTS = listOf(
        AiAnalyst(
            id = 1,
            name = "智析·安哨",
            icon = "🔮",
            title = "安全卫士",
            description = "专注欺诈检测，对风险极度敏感"
        ),
        AiAnalyst(
            id = 2,
            name = "智析·职导",
            icon = "🌊",
            title = "职业顾问",
            description = "侧重职业发展，挖掘岗位价值"
        ),
        AiAnalyst(
            id = 3,
            name = "智析·综合",
            icon = "🧠",
            title = "风险评估",
            description = "全面平衡，客观中立评估"
        )
    )

    /**
     * 生成三个视角的分析结果
     */
    fun analyzeAll(text: String, localResult: AnalysisResult): Map<String, AiAnalysisData> {
        return mapOf(
            ANALYSTS[0].name to analyzePerspective1(text, localResult, ANALYSTS[0]),
            ANALYSTS[1].name to analyzePerspective2(text, localResult, ANALYSTS[1]),
            ANALYSTS[2].name to analyzePerspective3(text, localResult, ANALYSTS[2])
        )
    }

    // ==========================================
    // 视角一：安全卫士 - 严格欺诈检测
    // ==========================================
    private fun analyzePerspective1(
        text: String, local: AnalysisResult, analyst: AiAnalyst
    ): AiAnalysisData {
        val dangerCount = local.dangerCount
        val warningCount = local.warningCount
        val hasHighSalary = Regex("月入过万|月薪过万|年薪\\d+万").containsMatchIn(text)
        val hasNoExp = Regex("经验不限|无需经验|无经验").containsMatchIn(text)
        val hasUpfront = Regex("先交|押金|保证金|培训费|报名费").containsMatchIn(text)
        val hasOverseas = Regex("境外|出国|海外|缅甸|柬埔寨").containsMatchIn(text)

        // 严格评分 - 比本地评分更严
        var score = local.score
        if (hasHighSalary && hasNoExp) score -= 15
        if (hasUpfront) score -= 25
        if (hasOverseas) score -= 30
        if (local.fraudFindings.size >= 2) score -= 10
        score = score.coerceIn(0, 100)

        val riskLevel = when {
            score >= 75 -> "safe"
            score >= 50 -> "suspicious"
            else -> "dangerous"
        }

        val keyFindings = buildList {
            if (local.fraudFindings.isNotEmpty()) {
                add("检测到 ${local.fraudFindings.size} 项欺诈特征")
                local.fraudFindings.take(3).forEach { f ->
                    add("${f.icon} ${f.title}")
                }
            }
            if (hasHighSalary && hasNoExp) {
                add("💰 高薪+无经验组合，典型诱饵特征")
            }
        }

        val redFlags = buildList {
            if (hasUpfront) add("要求先交费，极为危险！")
            if (hasOverseas) add("涉及境外招聘，高危！")
            if (dangerCount >= 2) add("多项高风险特征叠加")
            if (hasHighSalary && hasNoExp) add("薪资与要求严重不匹配")
        }

        return AiAnalysisData(
            providerName = analyst.name,
            aiRiskScore = score,
            aiRiskLevel = riskLevel,
            aiExplanation = generateExplanation1(score, local, text),
            aiKeyFindings = keyFindings,
            aiRedFlags = redFlags,
            salaryAssessment = if (hasHighSalary)
                "薪资水平较高，但需结合要求判断是否合理。建议对比同地区同岗位的平均薪资。"
            else "薪资信息需进一步确认，建议在面试中详细了解薪资结构和发放方式。",
            requirementAnalysis = if (hasNoExp)
                "门槛较低，适合入门但需确认公司是否有完善的培训体系。"
            else "有明确的经验或技能要求，相对正规。",
            companyAssessment = if (Regex("公司介绍|公司简介|关于我们").containsMatchIn(text))
                "公司信息较完整，但仍建议通过企查查等渠道核实。"
            else "公司信息不够透明，建议主动了解公司背景。",
            hiddenRisks = buildList {
                if (dangerCount > 0) add("存在 $dangerCount 项高风险特征，需高度警惕")
                if (warningCount > 0) add("有 $warningCount 项可疑指标，建议重点核实")
                if (!text.contains("五险一金")) add("未提及五险一金等基本保障")
            },
            advantages = buildList {
                if (dangerCount == 0) add("未检测到明显高风险信号")
                if (text.contains("五险一金") || text.contains("社保")) add("提供五险一金等基本保障")
                if (text.contains("双休") || text.contains("周末双休")) add("周末双休，工作生活平衡")
            },
            aiAdvice = buildList {
                if (score < 60) add("强烈建议谨慎考虑，优先选择其他更可靠的岗位")
                if (hasUpfront) add("任何入职前收费都是违法的，请立即拒绝")
                if (hasOverseas) add("境外高薪招聘极可能是骗局，请立即向公安机关举报")
                add("建议通过天眼查、企查查核实公司工商信息")
                add("面试前告知亲友面试地点，注意人身安全")
            }
        )
    }

    // ==========================================
    // 视角二：职业顾问 - 职业发展导向
    // ==========================================
    private fun analyzePerspective2(
        text: String, local: AnalysisResult, analyst: AiAnalyst
    ): AiAnalysisData {
        val hasTraining = Regex("培训|学习|成长|培养|晋升").containsMatchIn(text)
        val hasBenefits = Regex("五险一金|双休|年假|年终奖|补贴").containsMatchIn(text)
        val hasClearReq = Regex("大专|本科|硕士|\\d+年.*经验|熟练|精通").containsMatchIn(text)
        val hasDev = Regex("晋升|发展空间|职业规划|晋升通道").containsMatchIn(text)
        val textLength = text.length

        // 职业发展评分 - 侧重成长性
        var score = local.score
        if (hasTraining) score += 10
        if (hasDev) score += 10
        if (hasBenefits) score += 5
        if (hasClearReq) score += 5
        if (textLength > 500) score += 5
        score -= local.dangerCount * 5
        score = score.coerceIn(0, 100)

        val riskLevel = when {
            score >= 75 -> "safe"
            score >= 50 -> "suspicious"
            else -> "dangerous"
        }

        return AiAnalysisData(
            providerName = analyst.name,
            aiRiskScore = score,
            aiRiskLevel = riskLevel,
            aiExplanation = generateExplanation2(score, local, text),
            aiKeyFindings = buildList {
                if (hasDev) add("明确的职业发展通道，有利于长期发展")
                if (hasTraining) add("提供培训成长机会，加分项")
                if (hasBenefits) add("福利待遇较完善")
                if (textLength > 800) add("岗位描述详细，公司态度认真")
            },
            redFlags = buildList {
                if (!hasBenefits) add("未提及基本福利待遇")
                if (!hasClearReq) add("任职要求不够明确")
                if (!hasDev) add("未说明晋升机制和发展空间")
            },
            salaryAssessment = if (Regex("\\d+[-~-]\\d+千|\\d+[-~-]\\d+万").containsMatchIn(text))
                "薪资范围明确，透明度好。建议结合行业平均水平评估竞争力。"
            else "薪资为面议，建议在沟通中主动了解薪资结构和范围。",
            requirementAnalysis = if (hasClearReq)
                "要求明确，有助于精准匹配。建议仔细对照自身条件。"
            else "要求较为模糊，建议在面试中详细了解具体工作内容。",
            companyAssessment = if (Regex("公司介绍|公司简介|关于我们|主营|业务").containsMatchIn(text))
                "公司介绍较为完整，显示了良好的透明度。"
            else "公司信息较少，建议主动了解公司主营业务和规模。",
            hiddenRisks = buildList {
                if (local.dangerCount > 0) add("存在欺诈风险信号，需优先排除")
                if (!hasDev) add("缺乏职业发展信息，成长路径不明")
                if (!hasBenefits) add("福利待遇信息不完整")
            },
            advantages = buildList {
                if (hasDev) add("有清晰的晋升通道")
                if (hasTraining) add("重视员工培养")
                if (hasBenefits) add("福利体系完善")
                if (textLength > 500) add("岗位描述详细，可信度较高")
            },
            aiAdvice = buildList {
                add("面试时重点了解团队氛围和日常工作内容")
                if (!hasDev) add("主动询问公司的晋升机制和培训体系")
                add("对比同行业同级别的薪资水平，判断竞争力")
                add("如果有机会，建议实地参观公司了解工作环境")
            }
        )
    }

    // ==========================================
    // 视角三：综合评估 - 客观中立
    // ==========================================
    private fun analyzePerspective3(
        text: String, local: AnalysisResult, analyst: AiAnalyst
    ): AiAnalysisData {
        val score = local.score

        // 综合各项指标
        val transparencyScore = FraudDetector.calculateTransparency(text)
        val hasStructure = Regex("职位描述|任职要求|福利待遇|工作地址|公司介绍").containsMatchIn(text)
        val salaryClear = Regex("\\d+[-~-]\\d+千|\\d+[-~-]\\d+万|\\d+K-\\d+K").containsMatchIn(text)

        val riskLevel = when {
            score >= 80 -> "safe"
            score >= 60 -> "suspicious"
            else -> "dangerous"
        }

        return AiAnalysisData(
            providerName = analyst.name,
            aiRiskScore = score,
            aiRiskLevel = riskLevel,
            aiExplanation = generateExplanation3(score, local, text),
            aiKeyFindings = buildList {
                add("综合评分 ${score}/100，${riskLevelText(riskLevel)}")
                if (hasStructure) add("岗位信息结构完整，便于分析")
                if (!salaryClear) add("薪资信息不够透明")
                if (local.dangerCount > 0) add("存在 ${local.dangerCount} 项高风险信号需关注")
            },
            redFlags = buildList {
                if (!salaryClear) add("薪资范围不明确")
                if (!hasStructure) add("岗位描述结构混乱，信息不完整")
                if (transparencyScore < 50) add("信息透明度偏低")
                local.fraudFindings.filter { it.severity == FraudSeverity.DANGER }.forEach {
                    add(it.title)
                }
            },
            salaryAssessment = if (salaryClear)
                "薪资信息明确。建议通过招聘平台或行业报告了解同岗位市场行情，评估竞争力。"
            else "薪资不透明是一个需要注意的信号。正规岗位通常会明确薪资范围。",
            requirementAnalysis = if (Regex("大专|本科|\\d+年.*经验").containsMatchIn(text))
                "有明确的学历和经验要求，与大多数正规岗位一致。"
            else "要求较为宽泛，建议确认是否有完善的入职培训和指导机制。",
            companyAssessment = when {
                Regex("公司介绍|公司简介|关于我们").containsMatchIn(text) &&
                    Regex("\\d+[-~-]\\d+人|规模|主营").containsMatchIn(text) -> "公司信息完整度高，建议进一步通过工商信息核实。"
                Regex("公司介绍|公司简介|关于我们").containsMatchIn(text) -> "有公司介绍但不够详细，建议了解公司规模和主营业务。"
                else -> "缺少公司介绍，透明度不足。强烈建议通过企查查核实。"
            },
            hiddenRisks = buildList {
                if (!salaryClear) add("薪资不透明可能隐藏问题")
                if (transparencyScore < 60) add("整体信息透明度偏低")
                if (local.dangerCount > 0) add("${local.dangerCount} 项高风险特征需要优先处理")
            },
            advantages = buildList {
                if (hasStructure) add("信息结构完整，公司态度专业")
                if (salaryClear) add("薪资透明，减少沟通成本")
                if (transparencyScore >= 70) add("整体透明度高，可信度较好")
                if (local.dangerCount == 0 && local.warningCount == 0) add("未检测到任何风险信号")
            },
            aiAdvice = buildList {
                add("综合来看，该岗位${if (score >= 80) "较为可靠" else if (score >= 60) "存在一些需要关注的问题" else "风险较高，建议谨慎"}")
                add("建议多渠道了解公司口碑，如知乎、脉脉等平台")
                add("面试时多观察公司环境、员工状态等细节")
                add("相信直觉，如果感觉不对劲，宁可放弃")
            }
        )
    }

    private fun generateExplanation1(score: Int, local: AnalysisResult, text: String): String {
        return when {
            score < 40 -> "从安全角度审视，该岗位存在多项严重风险信号。特别是${local.fraudFindings.firstOrNull()?.let { "${it.title}" } ?: "多项异常特征"}，建议立即远离。正规招聘不会出现这些特征。"
            score < 60 -> "该岗位存在一些值得警惕的特征。虽然不是所有问题都指向诈骗，但建议在投递前充分核实公司信息，面试时重点关注可疑之处。"
            score < 80 -> "整体风险可控，但仍有少数需要关注的方面。建议按照常规求职流程进行，注意保护个人信息安全。"
            else -> "经过严格审核，该岗位未发现明显的欺诈特征。信息完整度较高，可以进一步了解。但仍然建议保持基本的防范意识。"
        }
    }

    private fun generateExplanation2(score: Int, local: AnalysisResult, text: String): String {
        return when {
            score < 40 -> "从职业发展角度看，该岗位的描述信息不足以支撑一个可靠的职业判断。加上风险信号较多，建议将精力放在其他更有前景的机会上。"
            score < 60 -> "该岗位有一定的职业发展潜力，但同时存在一些不确定因素。建议在面试中深入了解团队状况、业务发展方向和培训机制后再做决定。"
            score < 80 -> "该岗位在职业发展方面有一些亮点，如${if (Regex("培训|学习|晋升").containsMatchIn(text)) "提到了培训或晋升机会" else "信息相对完整"}。建议进一步了解具体的发展路径。"
            else -> "从职业发展角度看，该岗位信息完整，结构清晰，展现了良好的专业性。如果有符合您职业规划的方向，值得投递一试。"
        }
    }

    private fun generateExplanation3(score: Int, local: AnalysisResult, text: String): String {
        return when {
            score < 40 -> "综合评估结果不理想。${local.fraudFindings.size} 项风险特征的叠加效应显著，岗位的整体可靠性存疑。强烈建议重新考虑。"
            score < 60 -> "综合评估显示该岗位存在一些矛盾和不确定因素。建议在投入更多精力之前，先通过电话或在线沟通初步了解情况。"
            score < 80 -> "综合来看，该岗位基本可靠，但仍有提升空间。建议在面试中重点关注我们标注的可疑点，做出全面判断。"
            else -> "综合评估结果良好。岗位信息完整、透明，各项指标均处于健康水平。可以按照正常求职流程推进。"
        }
    }

    private fun riskLevelText(level: String): String = when (level) {
        "safe" -> "较为安全"
        "suspicious" -> "需要关注"
        else -> "风险较高"
    }
}
