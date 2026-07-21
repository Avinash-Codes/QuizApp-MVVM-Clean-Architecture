package com.mcqquiz.data.mapper

import com.mcqquiz.data.local.entity.ModuleEntity
import com.mcqquiz.data.remote.dto.ModuleDto
import com.mcqquiz.domain.model.Module
import com.mcqquiz.domain.model.ModuleStatus

// 1. Map Network (DTO) -> Database (Entity)
fun ModuleDto.toEntity(): ModuleEntity {
    return ModuleEntity(
        id = this.id,
        title = this.title,
        description = this.description,
        status = ModuleStatus.NOT_STARTED.name,
        score = 0,
        totalQuestions = 0,
        questionsUrl = this.questionsUrl
    )
}

// 2. Map Database (Entity) -> Domain (UI Model)
fun ModuleEntity.toDomain(): Module {
    return Module(
        id = this.id,
        title = this.title,
        description = this.description,
        status = runCatching { ModuleStatus.valueOf(this.status) }.getOrDefault(ModuleStatus.NOT_STARTED),
        score = this.score,
        totalQuestions = this.totalQuestions,
        questionsUrl = this.questionsUrl
    )
}

