package com.prewave.edgetree.repository

import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.jooq.impl.SQLDataType
import org.springframework.stereotype.Repository

@Repository
class EdgeRepository(private val dsl: DSLContext) {

    private val edge = DSL.table("edge")
    private val fromId = DSL.field("from_id", SQLDataType.INTEGER)
    private val toId = DSL.field("to_id", SQLDataType.INTEGER)

    fun existsEdge(from: Int, to: Int): Boolean {
        return dsl.fetchExists(
            dsl.selectOne()
                .from(edge)
                .where(fromId.eq(from))
                .and(toId.eq(to))
        )
    }

    fun createEdge(from: Int, to: Int) {
        dsl.insertInto(edge)
            .columns(fromId, toId)
            .values(from, to)
            .execute()
    }

    fun deleteEdge(from: Int, to: Int): Int {
        return dsl.deleteFrom(edge)
            .where(fromId.eq(from))
            .and(toId.eq(to))
            .execute()
    }

    fun nodeExists(nodeId: Int): Boolean {
        return dsl.fetchExists(
            dsl.selectOne()
                .from(edge)
                .where(fromId.eq(nodeId))
                .or(toId.eq(nodeId))
        )
    }

    /**
     * Fetches all edges in the subtree rooted at the given node using a recursive CTE.
     * This is optimized for performance - fetches all descendants in a single query.
     */
    fun getSubtreeEdges(rootNodeId: Int): List<Pair<Int, Int>> {
        // Using PostgreSQL recursive CTE for efficient tree traversal
        val subtree = DSL.name("subtree")
        val subtreeFromId = DSL.field(DSL.name("subtree", "from_id"), SQLDataType.INTEGER)
        val subtreeToId = DSL.field(DSL.name("subtree", "to_id"), SQLDataType.INTEGER)

        // Use qualified field names to avoid ambiguity in the join
        val edgeFromId = DSL.field(DSL.name("edge", "from_id"), SQLDataType.INTEGER)
        val edgeToId = DSL.field(DSL.name("edge", "to_id"), SQLDataType.INTEGER)

        val result = dsl.withRecursive(subtree)
            .`as`(
                // Base case: edges starting from root node
                dsl.select(fromId, toId)
                    .from(edge)
                    .where(fromId.eq(rootNodeId))
                    .unionAll(
                        // Recursive case: edges starting from children
                        dsl.select(edgeFromId, edgeToId)
                            .from(edge)
                            .join(subtree)
                            .on(edgeFromId.eq(subtreeToId))
                    )
            )
            .select(subtreeFromId, subtreeToId)
            .from(subtree)
            .fetch()

        return result.map { record ->
            Pair(record.get(subtreeFromId)!!, record.get(subtreeToId)!!)
        }
    }

    fun getDirectChildren(nodeId: Int): List<Int> {
        return dsl.select(toId)
            .from(edge)
            .where(fromId.eq(nodeId))
            .fetch()
            .map { it.get(toId)!! }
    }
}
