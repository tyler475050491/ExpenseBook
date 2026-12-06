package com.workbuddy.moneybook.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workbuddy.moneybook.ui.components.BackHeader
import com.workbuddy.moneybook.ui.components.SectionCard
import com.workbuddy.moneybook.ui.components.ThinDivider

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        BackHeader(title = "关于软件", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Spacer(Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "🧾", fontSize = 38.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "手机记账",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "版本 1.0.0",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SectionCard {
                Text(
                    text = "一款纯本地的生活记账工具。记账、看汇总、导数据，全部离线完成，不联网、不上传、不需要注册账号。",
                    fontSize = 13.sp,
                    lineHeight = 21.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SectionCard {
                InfoLine("软件名称", "手机记账")
                InfoLine("版本号", "1.0.0 (build 1)")
                InfoLine("包名", "com.workbuddy.moneybook")
                InfoLine("适配机型", "Android 8.0 及以上")
                InfoLine("数据存储", "手机本地 SQLite 数据库")
            }

            SectionCard {
                Text(
                    text = "主要功能",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                FeatureLine("📝", "快速记账：内置 40+ 生活分类，支持自定义分类与图标")
                FeatureLine("📅", "按天、按月查看明细，支持往前翻查历史各月份")
                FeatureLine("📊", "月度汇总：分类占比、分类排行、近 6 个月趋势")
                FeatureLine("🎯", "月度预算：本月花超了随时看得见")
                FeatureLine("💾", "数据备份：JSON 完整备份、CSV 表格导出，可导入恢复")
                FeatureLine("🌙", "深浅色主题，跟随系统自动切换")
            }

            Text(
                text = "数据保存在本机，卸载前请先导出备份。",
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
            )
        }
    }
}

@Composable
fun HelpScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        BackHeader(title = "使用说明", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Spacer(Modifier.height(6.dp))
            SectionCard {
                StepLine(1, "记一笔", "在「明细」页点右下角「记一笔」，选择支出/收入，点选分类，用数字键盘输入金额，按需填写日期与备注后保存。")
                Spacer(Modifier.height(10.dp))
                ThinDivider()
                Spacer(Modifier.height(10.dp))
                StepLine(2, "查明细", "首页按天分组显示本月流水，左右箭头切换月份，点某一条可修改，长按可删除。")
                Spacer(Modifier.height(10.dp))
                ThinDivider()
                Spacer(Modifier.height(10.dp))
                StepLine(3, "看汇总", "「汇总」页可切换支出/收入，查看本月总额、日均、分类占比环形图、分类排行与近 6 个月趋势。")
                Spacer(Modifier.height(10.dp))
                ThinDivider()
                Spacer(Modifier.height(10.dp))
                StepLine(4, "管分类", "「我的 → 分类管理」可新增分类、修改名称与图标；删除分类不会删除账目，相关账目会变为「未分类」。")
                Spacer(Modifier.height(10.dp))
                ThinDivider()
                Spacer(Modifier.height(10.dp))
                StepLine(5, "备份与迁移", "「我的 → 数据管理」可导出 JSON 完整备份或 CSV 明细；换机时把 JSON 文件拷到新手机，用「导入备份」恢复即可。")
            }

            SectionCard {
                Text(
                    text = "小贴士",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                TipLine("金额支持两位小数，最多 8 位整数。")
                TipLine("补记昨天的消费：在记账页点「日期」改成昨天即可。")
                TipLine("导入时选「覆盖导入」会清空现有数据，建议先导出备份。")
                TipLine("CSV 文件带 UTF-8 BOM，Excel / WPS 直接打开不乱码。")
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun FeatureLine(emoji: String, text: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = emoji, fontSize = 13.sp)
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 12.5.sp,
            lineHeight = 19.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StepLine(index: Int, title: String, text: String) {
    Row {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$index",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(Modifier.width(9.dp))
        Column {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = text,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TipLine(text: String) {
    Text(
        text = "· $text",
        fontSize = 12.5.sp,
        lineHeight = 20.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}