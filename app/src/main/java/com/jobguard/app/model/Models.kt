package com.jobguard.app.model

/**
 * 欺诈检测结果
 */
data class FraudFinding(
    val id: String,
    val title: String,
    val severity: FraudSeverity,
    val icon: String,
    val description: String,
    val advice: String,
    val matchedKeywords: List<String> = emptyList()
)

enum class FraudSeverity {
    DANGER,
    WARNING,
    SAFE
}

/**
 * 分析块 - 岗位分析的某个方面
 */
data class AnalysisBlock(
    val icon: String,
    val title: String,
    val results: List<AnalysisItem>
)

data class AnalysisItem(
    val type: ItemType,
    val text: String
)

enum class ItemType {
    GOOD,
    WARNING,
    INFO
}

/**
 * 综合评分
 */
data class SubScores(
    val trust: Int,
    val transparency: Int,
    val reason: Int
)

/**
 * 建议项
 */
data class AdviceItem(
    val icon: String,
    val text: String
)

/**
 * 完整分析结果
 */
data class AnalysisResult(
    val score: Int,
    val subScores: SubScores,
    val fraudFindings: List<FraudFinding>,
    val dangerCount: Int,
    val warningCount: Int,
    val analysisBlocks: List<AnalysisBlock>,
    val advice: List<AdviceItem>,
    val riskLevel: RiskLevel,
    val riskLabel: String,
    val aiAnalyses: Map<String, AiAnalysisData> = emptyMap(),  // 多个 AI 分析结果对比
    val aiConsensusScore: Int? = null                           // AI 共识评分（综合多个AI）
)

/**
 * AI 分析数据（单个 AI 的分析结果）
 */
data class AiAnalysisData(
    val providerName: String = "",      // AI 提供商名称
    val aiRiskScore: Int = 0,           // AI 评分（0-100）
    val aiRiskLevel: String = "unknown", // safe / suspicious / dangerous
    val aiExplanation: String = "",      // AI 风险评估说明
    val aiKeyFindings: List<String> = emptyList(), // AI 关键发现
    val aiRedFlags: List<String> = emptyList(),   // AI 危险信号
    val salaryAssessment: String = "",   // AI 薪资评估
    val requirementAnalysis: String = "", // AI 要求分析
    val companyAssessment: String = "",  // AI 公司评估
    val hiddenRisks: List<String> = emptyList(), // AI 发现的潜在风险
    val advantages: List<String> = emptyList(),   // 岗位亮点
    val aiAdvice: List<String> = emptyList(),     // AI 建议
    val rawResponse: String = ""         // AI 原始回复
)

enum class RiskLevel {
    SAFE,
    WARNING,
    DANGER
}

/**
 * 页面状态
 */
sealed class UiState {
    data object Home : UiState()
    data object Analyzing : UiState()
    data class Result(val analysis: AnalysisResult) : UiState()
    data class Error(val message: String) : UiState()
}

/**
 * 输入方式
 */
enum class InputMethod {
    GALLERY,
    CAMERA,
    TEXT
}
