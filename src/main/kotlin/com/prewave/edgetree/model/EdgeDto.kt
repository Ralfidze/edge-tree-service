package com.prewave.edgetree.model

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

data class CreateEdgeRequest(
    val fromId: Int,
    val toId: Int
)

data class EdgeResponse(
    val fromId: Int,
    val toId: Int
)

data class TreeNode(
    val nodeId: Int,
    val children: MutableList<TreeNode> = mutableListOf()
)
