package com.jobguard.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jobguard.app.analyzer.LocalAiAnalyzer
import com.jobguard.app.model.*
import com.jobguard.app.ui.components.*
import com.jobguard.app.ui.theme.*

@Composable
fun ResultScreen(
    result: AnalysisResult,
    onReAnalyze: () -> Unit,
    onBackHome: () -> Unit,
    onShareReport: () -> Unit
) {
    val scrollState = rememberScrollState()
    val aiCount = result.aiAnalyses.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 顶部
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(GradientStart, GradientEnd)
                    )
                )
                .padding(top = 48.dp, bottom = 16.dp, start = 20.dp, end = 20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🛡️", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "分析报告",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    if (aiCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "🤖 ${aiCount}AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "安全评分 ${result.score}/100 · ${result.riskLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // ===== 1. 安全评分卡片 =====
            ScoreCard(result = result)

            // ===== 2. 三 AI 对比分析 =====
            if (aiCount > 0) {
                AiComparisonSection(result = result)
            }

            // ===== 3. 欺诈检测结果 =====
            FraudSection(result = result)

            // ===== 4. 岗位内容解读 =====
            AnalysisSection(result = result)

            // ===== 5. 综合建议 =====
            AdviceSection(result = result)

            // ===== 6. 操作按钮 =====
            Spacer(modifier = Modifier.height(12.dp))
            GradientButton(
                text = "重新分析",
                icon = "🔄",
                onClick = onReAnalyze
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onShareReport,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("📤 分享报告", fontWeight = FontWeight.Medium)
                }
                OutlinedButton(
                    onClick = onBackHome,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🏠 返回首页", fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ==========================================
// 评分卡片
// ==========================================
@Composable
private fun ScoreCard(result: AnalysisResult) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "安全风险评估",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                RiskBadge(
                    riskLevel = result.riskLevel.name.lowercase(),
                    label = result.riskLabel
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 评分环
            ScoreRing(score = result.score)

            Spacer(modifier = Modifier.width(24.dp))

            // 子分数
            Column(modifier = Modifier.weight(1f)) {
                ScoreBar(label = "可信度", score = result.subScores.trust)
                Spacer(modifier = Modifier.height(10.dp))
                ScoreBar(label = "透明度", score = result.subScores.transparency)
                Spacer(modifier = Modifier.height(10.dp))
                ScoreBar(label = "合理性", score = result.subScores.reason)
            }
        }
    }
}

// ==========================================
// 三 AI 对比分析区域
// ==========================================
@Composable
private fun AiComparisonSection(result: AnalysisResult) {
    Spacer(modifier = Modifier.height(12.dp))

    // 标题
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "🤖", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "三 AI 对比分析",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.weight(1f))
            // 共识评分
            val consensus = result.aiConsensusScore
            if (consensus != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PrimaryContainer
                ) {
                    Text(
                        text = "共识 ${consensus}/100",
                        style = MaterialTheme.typography.labelSmall,
                        color = Primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "三个 AI 分析师从不同角度评估同一岗位，结果互相对比",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 每个 AI 分析师卡片
        val analysts = LocalAiAnalyzer.ANALYSTS
        // 确保按分析师顺序展示
        analysts.forEach { analyst ->
            val aiData = result.aiAnalyses[analyst.name]
            if (aiData != null) {
                AiAnalystCard(analyst = analyst, data = aiData)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/**
 * 单个 AI 分析师结果卡片
 */
@Composable
private fun AiAnalystCard(
    analyst: LocalAiAnalyzer.AiAnalyst,
    data: AiAnalysisData
) {
    val riskColor = when (data.aiRiskLevel) {
        "safe" -> ScoreHigh
        "suspicious" -> ScoreMedium
        else -> ScoreLow
    }
    val riskLabel = when (data.aiRiskLevel) {
        "safe" -> "安全"
        "suspicious" -> "可疑"
        else -> "危险"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // 分析师头部
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = analyst.icon, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = analyst.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = analyst.title + " · " + analyst.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
                // 评分 + 等级
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${data.aiRiskScore}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = riskColor
                    )
                    Text(
                        text = riskLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = riskColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 评分条
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction = data.aiRiskScore / 100f)
                        .clip(RoundedCornerShape(3.dp))
                        .background(riskColor)
                )
            }

            // 说明
            if (data.aiExplanation.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = data.aiExplanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp
                )
            }

            // 关键发现（折叠）
            var expanded by remember { mutableStateOf(false) }
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.height(28.dp)
            ) {
                Text(
                    text = if (expanded) "▲ 收起详情" else "▼ 查看完整分析",
                    style = MaterialTheme.typography.labelSmall,
                    color = Primary
                )
            }

            if (expanded) {
                // 关键发现
                if (data.aiKeyFindings.isNotEmpty()) {
                    Text(
                        text = "📌 发现",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    data.aiKeyFindings.forEach { finding ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = WarningContainer.copy(alpha = 0.3f),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "• $finding",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // 危险信号
                if (data.aiRedFlags.isNotEmpty()) {
                    Text(
                        text = "🚩 危险信号",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Danger
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    data.aiRedFlags.forEach { flag ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DangerContainer.copy(alpha = 0.4f),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "🚨 $flag",
                                style = MaterialTheme.typography.bodySmall,
                                color = Danger,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // 亮点
                if (data.advantages.isNotEmpty()) {
                    Text(
                        text = "✨ 亮点",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Secondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    data.advantages.forEach { adv ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SecondaryContainer.copy(alpha = 0.3f),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "✅ $adv",
                                style = MaterialTheme.typography.bodySmall,
                                color = Secondary,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // 建议
                if (data.aiAdvice.isNotEmpty()) {
                    Text(
                        text = "💡 建议",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    data.aiAdvice.forEach { adv ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PrimaryContainer.copy(alpha = 0.3f),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "• $adv",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 欺诈检测区域（本地规则）
// ==========================================
@Composable
private fun FraudSection(result: AnalysisResult) {
    Spacer(modifier = Modifier.height(12.dp))
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "🚨", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "欺诈特征检测",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (result.fraudFindings.isEmpty()) {
            SafeResultCard()
        } else {
            // 统计
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(value = "${result.dangerCount}", label = "高风险", color = Danger)
                StatItem(value = "${result.warningCount}", label = "需关注", color = Warning)
                StatItem(value = "${result.fraudFindings.size}", label = "总计", color = Primary)
            }

            Spacer(modifier = Modifier.height(12.dp))

            result.fraudFindings.forEach { finding ->
                FraudResultCard(finding = finding)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ==========================================
// 岗位分析区域
// ==========================================
@Composable
private fun AnalysisSection(result: AnalysisResult) {
    Spacer(modifier = Modifier.height(12.dp))
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "📋", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "岗位内容解读",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        result.analysisBlocks.forEach { block ->
            AnalysisBlockCard(block = block)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AnalysisBlockCard(block: AnalysisBlock) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = block.icon, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = block.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            block.results.forEach { item ->
                val bgColor = when (item.type) {
                    ItemType.GOOD -> SecondaryContainer.copy(alpha = 0.5f)
                    ItemType.WARNING -> WarningContainer.copy(alpha = 0.5f)
                    ItemType.INFO -> InfoContainer.copy(alpha = 0.5f)
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = bgColor,
                    modifier = Modifier.padding(vertical = 3.dp)
                ) {
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(8.dp),
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// 建议区域
// ==========================================
@Composable
private fun AdviceSection(result: AnalysisResult) {
    Spacer(modifier = Modifier.height(12.dp))
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "💡", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "求职建议",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        result.advice.forEach { item ->
            AdviceCard(item = item)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AdviceCard(item: AdviceItem) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = PrimaryContainer.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(text = item.icon, fontSize = 18.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = item.text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
