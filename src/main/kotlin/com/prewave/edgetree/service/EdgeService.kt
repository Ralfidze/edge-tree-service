package com.prewave.edgetree.service

import com.prewave.edgetree.exception.BadRequestException
import com.prewave.edgetree.exception.ConflictException
import com.prewave.edgetree.exception.ErrorType
import com.prewave.edgetree.exception.NotFoundException
import com.prewave.edgetree.model.EdgeResponse
import com.prewave.edgetree.model.TreeNode
import com.prewave.edgetree.repository.EdgeRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class EdgeService(private val edgeRepository: EdgeRepository) {

    private val logger = LoggerFactory.getLogger(EdgeService::class.java)

    fun createEdge(fromId: Int, toId: Int): EdgeResponse {
        logger.info("Creating edge from $fromId to $toId")

        if (fromId == toId) {
            throw BadRequestException(
                message = "from_id and to_id cannot be the same",
                errorType = ErrorType.INVALID_REQUEST_PARAMETER
            )
        }

        if (edgeRepository.existsEdge(fromId, toId)) {
            throw ConflictException(
                message = "Edge from $fromId to $toId already exists"
            )
        }

        edgeRepository.createEdge(fromId, toId
        return EdgeResponse(fromId, toId)
    }

    fun deleteEdge(fromId: Int, toId: Int) {
        logger.info("Deleting edge from $fromId to $toId")

        val deletedCount = edgeRepository.deleteEdge(fromId, toId)
        if (deletedCount == 0) {
            throw NotFoundException(
                message = "Edge from $fromId to $toId not found"
            )
        }
    }

    fun getTree(rootNodeId: Int): TreeNode {
        logger.info("Getting tree for root node $rootNodeId")

        val nodeExists = edgeRepository.nodeExists(rootNodeId)
        val hasChildren = edgeRepository.getDirectChildren(rootNodeId).isNotEmpty()

        if (!nodeExists && !hasChildren) {
            throw NotFoundException(
                message = "Node $rootNodeId not found in the tree"
            )
        }

        val edges = edgeRepository.getSubtreeEdges(rootNodeId)
        val tree = buildTree(rootNodeId, edges)
        return tree
    }
    
    private fun buildTree(rootId: Int, edges: List<Pair<Int, Int>>): TreeNode {
        val childrenMap = edges.groupBy({ it.first }, { it.second })
        return buildTreeIteratively(rootId, childrenMap)
    }

    private fun buildTreeIteratively(rootId: Int, childrenMap: Map<Int, List<Int>>): TreeNode {
        val root = TreeNode(rootId)
        val stack = ArrayDeque<TreeNode>()
        stack.addLast(root)

        while (stack.isNotEmpty()) {
            val current = stack.removeLast()
            val children = childrenMap[current.nodeId] ?: emptyList()

            for (childId in children) {
                val childNode = TreeNode(childId)
                current.children.add(childNode)
                stack.addLast(childNode)
            }
        }

        return root
    }
}
