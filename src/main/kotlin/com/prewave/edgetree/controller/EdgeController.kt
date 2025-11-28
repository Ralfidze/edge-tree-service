package com.prewave.edgetree.controller

import com.prewave.edgetree.model.CreateEdgeRequest
import com.prewave.edgetree.model.EdgeResponse
import com.prewave.edgetree.model.TreeNode
import com.prewave.edgetree.service.EdgeService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api")
class EdgeController(private val edgeService: EdgeService) {

    @PostMapping("/edges")
    fun createEdge(@Valid @RequestBody request: CreateEdgeRequest): ResponseEntity<EdgeResponse> {
        val edge = edgeService.createEdge(request.fromId, request.toId)
        return ResponseEntity.status(HttpStatus.CREATED).body(edge)
    }

    @DeleteMapping("/edges/{fromId}/{toId}")
    fun deleteEdge(
        @PathVariable fromId: Int,
        @PathVariable toId: Int
    ): ResponseEntity<Void> {
        edgeService.deleteEdge(fromId, toId)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/tree/{nodeId}")
    fun getTree(@PathVariable nodeId: Int): ResponseEntity<TreeNode> {
        val tree = edgeService.getTree(nodeId)
        return ResponseEntity.ok(tree)
    }
}
