/*
 * Copyright (C) 2014-2026 Philip Helger (www.helger.com)
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.graph.algo;

import java.util.function.ToIntFunction;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.debug.GlobalDebug;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.reflection.GenericReflection;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.CommonsLinkedHashMap;
import com.helger.collection.commons.CommonsLinkedHashSet;
import com.helger.collection.commons.ICommonsList;
import com.helger.collection.commons.ICommonsOrderedMap;
import com.helger.collection.commons.ICommonsOrderedSet;
import com.helger.graph.IMutableBaseGraph;
import com.helger.graph.IMutableBaseGraphNode;
import com.helger.graph.IMutableBaseGraphRelation;
import com.helger.graph.IMutableDirectedGraphNode;
import com.helger.graph.IMutableDirectedGraphRelation;

/**
 * Find the shortest path between 2 graph nodes, using Dijsktra's algorithm
 *
 * @author Philip Helger
 */
@Immutable
public final class Dijkstra
{
  private static final Logger LOGGER = LoggerFactory.getLogger (Dijkstra.class);

  @NotThreadSafe
  private static final class WorkElement <N extends IMutableBaseGraphNode <N, ?>>
  {
    private final N m_aFromNode;
    private final int m_nDistance;
    private final N m_aToNode;

    /**
     * Special constructor for the initial state
     *
     * @param nDistance
     *        Distance to use
     * @param aToNode
     *        to-node to use
     */
    public WorkElement (@Nonnegative final int nDistance, @NonNull final N aToNode)
    {
      this (null, nDistance, aToNode);
    }

    /**
     * Constructor.
     *
     * @param aFromNode
     *        The source node. May be <code>null</code> for the initial state.
     * @param nDistance
     *        The distance from the source node. Must be &ge; 0.
     * @param aToNode
     *        The target node. May not be <code>null</code>.
     */
    public WorkElement (@Nullable final N aFromNode, @Nonnegative final int nDistance, @NonNull final N aToNode)
    {
      ValueEnforcer.isGE0 (nDistance, "Distance");
      ValueEnforcer.notNull (aToNode, "ToNode");
      m_aFromNode = aFromNode;
      m_nDistance = nDistance;
      m_aToNode = aToNode;
    }

    /**
     * @return The source node. May be <code>null</code> for the initial state.
     */
    @Nullable
    public N getFromNode ()
    {
      return m_aFromNode;
    }

    /**
     * @return The ID of the source node, or <code>null</code> if no source node is present.
     */
    @Nullable
    public String getFromNodeID ()
    {
      return m_aFromNode == null ? null : m_aFromNode.getID ();
    }

    /**
     * @return The distance value. Always &ge; 0.
     */
    @Nonnegative
    public int getDistance ()
    {
      return m_nDistance;
    }

    /**
     * @return The target node. Never <code>null</code>.
     */
    @NonNull
    public N getToNode ()
    {
      return m_aToNode;
    }

    /**
     * @return The ID of the target node. Never <code>null</code>.
     */
    @NonNull
    public String getToNodeID ()
    {
      return m_aToNode.getID ();
    }

    /**
     * @return A string representation of this work element. Never <code>null</code> nor empty.
     */
    @NonNull
    @Nonempty
    public String getAsString ()
    {
      return "{" +
             (m_aFromNode == null ? "" : "'" + m_aFromNode.getID () + "',") +
             (m_nDistance == Integer.MAX_VALUE ? "Inf" : Integer.toString (m_nDistance)) +
             ",'" +
             m_aToNode.getID () +
             "'}";
    }
  }

  @NotThreadSafe
  private static final class WorkRow <N extends IMutableBaseGraphNode <N, ?>>
  {
    private final ICommonsOrderedMap <String, WorkElement <N>> m_aElements;

    /**
     * Constructor.
     *
     * @param nElements
     *        The expected number of elements. Must be &gt; 0.
     */
    public WorkRow (@Nonnegative (zeroAllowed = false) final int nElements)
    {
      ValueEnforcer.isGT0 (nElements, "Elements");
      m_aElements = new CommonsLinkedHashMap <> (nElements);
    }

    /**
     * Add a work element to this row.
     *
     * @param aElement
     *        The element to add. May not be <code>null</code>.
     */
    public void add (@NonNull final WorkElement <N> aElement)
    {
      ValueEnforcer.notNull (aElement, "Element");

      m_aElements.put (aElement.getToNodeID (), aElement);
    }

    /**
     * Get the work element for the specified node ID.
     *
     * @param sNodeID
     *        The node ID to search for. May be <code>null</code>.
     * @return The matching work element, or <code>null</code> if not found.
     */
    @Nullable
    public WorkElement <N> getElement (@Nullable final String sNodeID)
    {
      return m_aElements.get (sNodeID);
    }

    /**
     * @return The element with the smallest distance!
     */
    @NonNull
    public WorkElement <N> getClosestElement ()
    {
      WorkElement <N> ret = null;
      for (final WorkElement <N> aElement : m_aElements.values ())
        if (ret == null || aElement.getDistance () < ret.getDistance ())
          ret = aElement;

      if (ret == null)
        throw new IllegalStateException ("Cannot call this method without an element!");
      return ret;
    }

    /**
     * @return A mutable copy of all work elements in this row. Never <code>null</code>.
     */
    @NonNull
    @ReturnsMutableCopy
    public ICommonsList <WorkElement <N>> getAllElements ()
    {
      return m_aElements.copyOfValues ();
    }
  }

  /**
   * The result of a Dijkstra shortest path computation, containing the ordered list of nodes and
   * the total distance.
   *
   * @author Philip Helger
   * @param <N>
   *        The graph node type.
   */
  @Immutable
  public static final class Result <N extends IMutableBaseGraphNode <N, ?>>
  {
    private final ICommonsList <N> m_aResultNodes;
    private final int m_nResultDistance;

    /**
     * Constructor.
     *
     * @param aResultNodes
     *        The ordered list of nodes forming the shortest path. May not be <code>null</code> or
     *        empty.
     * @param nResultDistance
     *        The total distance of the shortest path. Must be &ge; 0.
     */
    public Result (@NonNull @Nonempty final ICommonsList <N> aResultNodes, @Nonnegative final int nResultDistance)
    {
      ValueEnforcer.notEmpty (aResultNodes, "EesultNodes");
      ValueEnforcer.isGE0 (nResultDistance, "Result Distance");
      m_aResultNodes = aResultNodes;
      m_nResultDistance = nResultDistance;
    }

    /**
     * @return A mutable copy of the ordered list of nodes forming the shortest path. Never
     *         <code>null</code>.
     */
    @NonNull
    @ReturnsMutableCopy
    public ICommonsList <N> getAllResultNodes ()
    {
      return m_aResultNodes.getClone ();
    }

    /**
     * @return The number of nodes in the shortest path. Always &ge; 0.
     */
    @Nonnegative
    public int getResultNodeCount ()
    {
      return m_aResultNodes.size ();
    }

    /**
     * @return The total distance of the shortest path. Always &ge; 0.
     */
    @Nonnegative
    public int getResultDistance ()
    {
      return m_nResultDistance;
    }

    /**
     * @return A human-readable string representation of this result containing the distance and the
     *         route. Never <code>null</code>.
     */
    @NonNull
    @Nonempty
    public String getAsString ()
    {
      final StringBuilder aSB = new StringBuilder ();
      aSB.append ("Distance ").append (m_nResultDistance).append (" for route {");
      int nIndex = 0;
      for (final N aNode : m_aResultNodes)
      {
        if (nIndex > 0)
          aSB.append (',');
        aSB.append ('\'').append (aNode.getID ()).append ('\'');
        nIndex++;
      }
      return aSB.append ('}').toString ();
    }
  }

  @PresentForCodeCoverage
  private static final Dijkstra INSTANCE = new Dijkstra ();

  private Dijkstra ()
  {}

  @Nullable
  private static <N extends IMutableBaseGraphNode <N, R>, R extends IMutableBaseGraphRelation <N, R>> R _getRelationFromLastMatch (@NonNull final WorkElement <N> aLastMatch,
                                                                                                                                   @NonNull final N aNode)
  {
    if (aNode.isDirected ())
    {
      // Directed

      // Cast to Object required for JDK command line compiler
      final Object aDirectedFromNode = aLastMatch.getToNode ();
      final Object aDirectedToNode = aNode;
      final IMutableDirectedGraphRelation r = ((IMutableDirectedGraphNode) aDirectedFromNode).getOutgoingRelationTo ((IMutableDirectedGraphNode) aDirectedToNode);
      return GenericReflection.uncheckedCast (r);
    }

    // Undirected
    return aLastMatch.getToNode ().getRelation (aNode);
  }

  /**
   * Apply Dijkstra's shortest path algorithm to find the shortest path between two nodes in the
   * provided graph.
   *
   * @param <N>
   *        The graph node type.
   * @param <R>
   *        The graph relation type.
   * @param aGraph
   *        The graph to search. May not be <code>null</code>.
   * @param sFromID
   *        The ID of the start node. May not be <code>null</code>.
   * @param sToID
   *        The ID of the end node. May not be <code>null</code>.
   * @param aRelationCostProvider
   *        A function that provides the cost for each relation. May not be <code>null</code>.
   * @return The result containing the shortest path and its total distance. Never
   *         <code>null</code>.
   * @throws IllegalArgumentException
   *         If the from or to node ID cannot be resolved.
   */
  public static <N extends IMutableBaseGraphNode <N, R>, R extends IMutableBaseGraphRelation <N, R>> Dijkstra.@NonNull Result <N> applyDijkstra (@NonNull final IMutableBaseGraph <N, R> aGraph,
                                                                                                                                                 @NonNull @Nonempty final String sFromID,
                                                                                                                                                 @NonNull @Nonempty final String sToID,
                                                                                                                                                 @NonNull final ToIntFunction <? super R> aRelationCostProvider)
  {
    final N aStartNode = aGraph.getNodeOfID (sFromID);
    if (aStartNode == null)
      throw new IllegalArgumentException ("Invalid From ID: " + sFromID);
    final N aEndNode = aGraph.getNodeOfID (sToID);
    if (aEndNode == null)
      throw new IllegalArgumentException ("Invalid To ID: " + sToID);

    // Ordered set for deterministic results
    final ICommonsOrderedSet <N> aAllRemainingNodes = new CommonsLinkedHashSet <> (aGraph.getAllNodes ().values ());

    if (GlobalDebug.isDebugMode ())
      LOGGER.info ("Starting Dijkstra on directed graph with " +
                   aAllRemainingNodes.size () +
                   " nodes starting from '" +
                   sFromID +
                   "' and up to '" +
                   sToID +
                   "'");

    // Map from to-node-id to element
    final ICommonsOrderedMap <String, WorkElement <N>> aAllMatches = new CommonsLinkedHashMap <> ();
    WorkElement <N> aLastMatch = null;
    WorkRow <N> aLastRow = null;
    int nIteration = 0;
    do
    {
      final WorkRow <N> aRow = new WorkRow <> (aAllRemainingNodes.size ());
      if (aLastRow == null)
      {
        // Initial row - no from node
        for (final N aNode : aAllRemainingNodes)
          if (aNode.equals (aStartNode))
          {
            // Start node has distance 0 to itself
            aRow.add (new WorkElement <> (0, aNode));
          }
          else
          {
            // All other elements have infinite distance to the start node (for
            // now)
            aRow.add (new WorkElement <> (Integer.MAX_VALUE, aNode));
          }
      }
      else
      {
        // All following rows
        for (final N aNode : aAllRemainingNodes)
        {
          // Find distance to last match
          final WorkElement <N> aPrevElement = aLastRow.getElement (aNode.getID ());

          // Get the relation from the last match to this node (may be null if
          // nodes are not connected)
          final R aRelation = Dijkstra.<N, R> _getRelationFromLastMatch (aLastMatch, aNode);
          if (aRelation != null)
          {
            // Nodes are related - check weight
            final int nNewDistance = aLastMatch.getDistance () + aRelationCostProvider.applyAsInt (aRelation);

            // Use only, if distance is shorter (=better) than before!
            if (nNewDistance < aPrevElement.getDistance ())
              aRow.add (new WorkElement <> (aLastMatch.getToNode (), nNewDistance, aNode));
            else
              aRow.add (aPrevElement);
          }
          else
          {
            // Nodes are not related - use result from previous row
            aRow.add (aPrevElement);
          }
        }
      }

      // Get the closest element of the current row
      final WorkElement <N> aClosest = aRow.getClosestElement ();

      if (GlobalDebug.isDebugMode ())
      {
        final StringBuilder aSB = new StringBuilder ("Iteration[").append (nIteration).append ("]: ");
        for (final WorkElement <N> e : aRow.getAllElements ())
          aSB.append (e.getAsString ());
        aSB.append (" ==> ").append (aClosest.getAsString ());
        LOGGER.info (aSB.toString ());
      }

      aAllRemainingNodes.remove (aClosest.getToNode ());
      aAllMatches.put (aClosest.getToNodeID (), aClosest);
      aLastMatch = aClosest;
      aLastRow = aRow;
      ++nIteration;

      if (aClosest.getToNode ().equals (aEndNode))
      {
        // We found the shortest way to the end node!
        break;
      }
    } while (true);

    // Now get the result path from back to front
    final int nResultDistance = aLastMatch.getDistance ();
    final ICommonsList <N> aResultNodes = new CommonsArrayList <> ();
    while (true)
    {
      aResultNodes.add (0, aLastMatch.getToNode ());
      // Are we at the start node?
      if (aLastMatch.getFromNode () == null)
        break;
      aLastMatch = aAllMatches.get (aLastMatch.getFromNodeID ());
      if (aLastMatch == null)
        throw new IllegalStateException ("Inconsistency!");
    }

    // Results
    return new Dijkstra.Result <> (aResultNodes, nResultDistance);
  }
}
