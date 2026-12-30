package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.game.AppLanguage
import com.example.game.Proximity

data class GameCopy(
    val timerReady: String,
    val timerRunning: String,
    val timerUrgent: String,
    val attemptsLabel: String,
    val attemptsLeftFormat: (Int) -> String,
    val promptStart: String,
    val promptTyping: String,
    val invalidRange: String,
    val duplicateFormat: (Int) -> String,
    val hintHigher: String,
    val hintLower: String,
    val proximityLabel: (Proximity) -> String,
    val rangeLabel: String,
    val historyEmpty: String,
    val submit: String,
    val winTitle: String,
    val winSubtitle: String,
    val lossAttemptsTitle: String,
    val lossTimeTitle: String,
    val lossSubtitle: String,
    val playAgain: String,
    val statTries: String,
    val statTime: String,
    val statLeft: String,
    val statStreak: String,
    val statBest: String,
    val statWins: String,
    val statPlayed: String,
    val rulesTitle: String,
    val rule1Title: String,
    val rule1Desc: String,
    val rule2Title: String,
    val rule2Desc: String,
    val rule3Title: String,
    val rule3Desc: String,
    val proTip: String,
    val newBest: String,
    val soundLabel: String,
    val resetStats: String,
    val close: String,
    val midpointFormat: (Int) -> String,
)

@Composable
fun rememberGameCopy(language: AppLanguage): GameCopy {
    val isHi = language == AppLanguage.HINGLISH

    val timerReady = stringResource(if (isHi) R.string.hi_timer_ready else R.string.en_timer_ready)
    val timerRunning = stringResource(if (isHi) R.string.hi_timer_running else R.string.en_timer_running)
    val timerUrgent = stringResource(if (isHi) R.string.hi_timer_urgent else R.string.en_timer_urgent)
    val attemptsLabel = stringResource(if (isHi) R.string.hi_attempts_label else R.string.en_attempts_label)
    val attemptsLeftTpl = stringResource(if (isHi) R.string.hi_attempts_left_fmt else R.string.en_attempts_left_fmt)
    val promptStart = stringResource(if (isHi) R.string.hi_prompt_start else R.string.en_prompt_start)
    val promptTyping = stringResource(if (isHi) R.string.hi_prompt_typing else R.string.en_prompt_typing)
    val invalidRange = stringResource(if (isHi) R.string.hi_invalid_range else R.string.en_invalid_range)
    val duplicateTpl = stringResource(if (isHi) R.string.hi_duplicate_guess else R.string.en_duplicate_guess)
    val hintHigher = stringResource(if (isHi) R.string.hi_hint_higher else R.string.en_hint_higher)
    val hintLower = stringResource(if (isHi) R.string.hi_hint_lower else R.string.en_hint_lower)
    val tempBurning = stringResource(if (isHi) R.string.hi_temp_burning else R.string.en_temp_burning)
    val tempHot = stringResource(if (isHi) R.string.hi_temp_hot else R.string.en_temp_hot)
    val tempWarm = stringResource(if (isHi) R.string.hi_temp_warm else R.string.en_temp_warm)
    val tempCold = stringResource(if (isHi) R.string.hi_temp_cold else R.string.en_temp_cold)
    val rangeLabel = stringResource(if (isHi) R.string.hi_range_label else R.string.en_range_label)
    val historyEmpty = stringResource(if (isHi) R.string.hi_history_empty else R.string.en_history_empty)
    val submit = stringResource(if (isHi) R.string.hi_submit else R.string.en_submit)
    val winTitle = stringResource(if (isHi) R.string.hi_win_title else R.string.en_win_title)
    val winSubtitle = stringResource(if (isHi) R.string.hi_win_subtitle else R.string.en_win_subtitle)
    val lossAttemptsTitle = stringResource(if (isHi) R.string.hi_loss_attempts_title else R.string.en_loss_attempts_title)
    val lossTimeTitle = stringResource(if (isHi) R.string.hi_loss_time_title else R.string.en_loss_time_title)
    val lossSubtitle = stringResource(if (isHi) R.string.hi_loss_subtitle else R.string.en_loss_subtitle)
    val playAgain = stringResource(if (isHi) R.string.hi_play_again else R.string.en_play_again)
    val statTries = stringResource(if (isHi) R.string.hi_stat_tries else R.string.en_stat_tries)
    val statTime = stringResource(if (isHi) R.string.hi_stat_time else R.string.en_stat_time)
    val statLeft = stringResource(if (isHi) R.string.hi_stat_left else R.string.en_stat_left)
    val statStreak = stringResource(if (isHi) R.string.hi_stat_streak else R.string.en_stat_streak)
    val statBest = stringResource(if (isHi) R.string.hi_stat_best else R.string.en_stat_best)
    val statWins = stringResource(if (isHi) R.string.hi_stat_wins else R.string.en_stat_wins)
    val statPlayed = stringResource(if (isHi) R.string.hi_stat_played else R.string.en_stat_played)
    val rulesTitle = stringResource(if (isHi) R.string.hi_rules_title else R.string.en_rules_title)
    val rule1Title = stringResource(if (isHi) R.string.hi_rule_1_title else R.string.en_rule_1_title)
    val rule1Desc = stringResource(if (isHi) R.string.hi_rule_1_desc else R.string.en_rule_1_desc)
    val rule2Title = stringResource(if (isHi) R.string.hi_rule_2_title else R.string.en_rule_2_title)
    val rule2Desc = stringResource(if (isHi) R.string.hi_rule_2_desc else R.string.en_rule_2_desc)
    val rule3Title = stringResource(if (isHi) R.string.hi_rule_3_title else R.string.en_rule_3_title)
    val rule3Desc = stringResource(if (isHi) R.string.hi_rule_3_desc else R.string.en_rule_3_desc)
    val proTip = stringResource(if (isHi) R.string.hi_pro_tip else R.string.en_pro_tip)
    val newBest = stringResource(if (isHi) R.string.hi_new_best else R.string.en_new_best)
    val soundLabel = stringResource(if (isHi) R.string.hi_sound_label else R.string.en_sound_label)
    val resetStats = stringResource(if (isHi) R.string.hi_reset_stats else R.string.en_reset_stats)
    val close = stringResource(if (isHi) R.string.hi_close else R.string.en_close)
    val midpointTpl = stringResource(if (isHi) R.string.hi_hint_mid else R.string.en_hint_mid)

    return GameCopy(
        timerReady = timerReady,
        timerRunning = timerRunning,
        timerUrgent = timerUrgent,
        attemptsLabel = attemptsLabel,
        attemptsLeftFormat = { count -> String.format(attemptsLeftTpl, count) },
        promptStart = promptStart,
        promptTyping = promptTyping,
        invalidRange = invalidRange,
        duplicateFormat = { value -> String.format(duplicateTpl, value) },
        hintHigher = hintHigher,
        hintLower = hintLower,
        proximityLabel = { proximity ->
            when (proximity) {
                Proximity.BURNING -> tempBurning
                Proximity.HOT -> tempHot
                Proximity.WARM -> tempWarm
                Proximity.COLD -> tempCold
                Proximity.EXACT -> winTitle
            }
        },
        rangeLabel = rangeLabel,
        historyEmpty = historyEmpty,
        submit = submit,
        winTitle = winTitle,
        winSubtitle = winSubtitle,
        lossAttemptsTitle = lossAttemptsTitle,
        lossTimeTitle = lossTimeTitle,
        lossSubtitle = lossSubtitle,
        playAgain = playAgain,
        statTries = statTries,
        statTime = statTime,
        statLeft = statLeft,
        statStreak = statStreak,
        statBest = statBest,
        statWins = statWins,
        statPlayed = statPlayed,
        rulesTitle = rulesTitle,
        rule1Title = rule1Title,
        rule1Desc = rule1Desc,
        rule2Title = rule2Title,
        rule2Desc = rule2Desc,
        rule3Title = rule3Title,
        rule3Desc = rule3Desc,
        proTip = proTip,
        newBest = newBest,
        soundLabel = soundLabel,
        resetStats = resetStats,
        close = close,
        midpointFormat = { mid -> String.format(midpointTpl, mid) },
    )
}
