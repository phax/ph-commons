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

import java.util.Comparator;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.base.debug.GlobalDebug;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.string.StringImplode;
import com.helger.collection.commons.CommonsTreeSet;
import com.helger.collection.commons.ICommonsList;
import com.helger.graph.IMutableGraphNode;
import com.helger.graph.IMutableGraphRelation;
import com.helger.graph.simple.ISimpleGraph;
import com.helger.graph.simple.SimpleGraph;
import com.helger.graph.simple.SimpleGraphObjectFastFactory;

/**
 * Find the minimum spanning tree of a graph, using Kruskal's algorithm.
 *
 * @author Philip Helger
 */
@Immutable
public final class Kruskal
{
  /**
   * The result of a Kruskal minimum spanning tree computation, containing the resulting graph and
   * total weight.
   *
   * @author Philip Helger
   */
  @NotThreadSafe
  public static final class Result
  {
    private final SimpleGraph m_aGraph;
    private final int m_nTotalWeight;

    /**
     * Constructor.
     *
     * @param aGraph
     *        The resulting minimum spanning tree graph. May not be <code>null</code>.
     * @param nTotalWeight
     *        The total weight of the minimum spanning tree.
     */
    public Result (@NonNull final SimpleGraph aGraph, final int nTotalWeight)
    {
      ValueEnforcer.notNull (aGraph, "Graph");
      m_aGraph = aGraph;
      m_nTotalWeight = nTotalWeight;
    }

    /**
     * @return The minimum spanning tree as a {@link SimpleGraph}. Never <code>null</code>.
     */
    @NonNull
    public SimpleGraph getGraph ()
    {
      return m_aGraph;
    }

    /**
     * @return The total weight of the minimum spanning tree.
     */
    public int getTotalWeight ()
    {
      return m_nTotalWeight;
    }

    /**
     * @return A human-readable string representation of this result containing the total weight and
     *         node IDs. Never <code>null</code>.
     */
    @NonNull
    @Nonempty
    public String getAsString ()
    {
      final StringBuilder aSB = new StringBuilder ();
      aSB.append ("Total weight ").append (m_nTotalWeight).append (" for nodes {");
      int nIndex = 0;
      for (final IMutableGraphNode aNode : m_aGraph.getAllNodes ().values ())
      {
        if (nIndex > 0)
          aSB.append (',');
        aSB.append ('\'').append (aNode.getID ()).append ('\'');
        nIndex++;
      }
      return aSB.append ('}').toString ();
    }
  }

  private static final Logger LOGGER = LoggerFactory.getLogger (Kruskal.class);

  @PresentForCodeCoverage
  private static final Kruskal INSTANCE = new Kruskal ();

  private Kruskal ()
  {}

  private static String _getWeightInfo (@NonNull final IMutableGraphRelation aRel,
                                        @NonNull @Nonempty final String sRelationCostAttr)
  {
    return "{" +
           StringImplode.getImploded (',', new CommonsTreeSet <> (aRel.getAllConnectedNodeIDs ())) +
           ":" +
           aRel.attrs ().getAsInt (sRelationCostAttr) +
           "}";
  }

  /**
   * Apply Kruskal's algorithm to find the minimum spanning tree of the provided undirected graph.
   *
   * @param aGraph
   *        The undirected graph to compute the minimum spanning tree for. May not be
   *        <code>null</code>.
   * @param sRelationCostAttr
   *        The name of the attribute on each relation that contains the integer cost/weight. May
   *        not be <code>null</code>.
   * @return The result containing the minimum spanning tree and total weight. Never
   *         <code>null</code>.
   */
  public static Kruskal.@NonNull Result applyKruskal (@NonNull final ISimpleGraph aGraph,
                                                      @NonNull @Nonempty final String sRelationCostAttr)
  {
    final ICommonsList <IMutableGraphRelation> aSortedRelations = aGraph.getAllRelationObjs ()
                                                                        .getSortedInline (Comparator.comparingInt (x -> x.attrs ()
                                                                                                                         .getAsInt (sRelationCostAttr)));
    if (GlobalDebug.isDebugMode ())
    {
      LOGGER.info ("Starting Kruskal on " + aSortedRelations.size () + " relations");
      LOGGER.info ("Sorted relations: " +
                   StringImplode.getImplodedMapped (';', aSortedRelations, x -> _getWeightInfo (x, sRelationCostAttr)));
    }

    final SimpleGraph ret = new SimpleGraph (new SimpleGraphObjectFastFactory ());
    // Duplicate all nodes from source graph
    for (final IMutableGraphNode aNode : aGraph.getAllNodes ().values ())
    {
      final IMutableGraphNode aNewNode = ret.createNode (aNode.getID ());
      aNewNode.attrs ().putAllIn (aNode.attrs ());
    }

    // Now start adding the relations (undirected!)
    int nRemainingRelations = aGraph.getNodeCount () - 1;
    int nTotalWeight = 0;
    for (final IMutableGraphRelation aRelation : aSortedRelations)
    {
      final int nWeight = aRelation.attrs ().getAsInt (sRelationCostAttr);
      final IMutableGraphRelation aNewRelation = ret.createRelation (aRelation.getNode1ID (), aRelation.getNode2ID ());
      aNewRelation.attrs ().putAllIn (aRelation.attrs ());
      if (ret.containsCycles ())
      {
        if (GlobalDebug.isDebugMode ())
          LOGGER.info ("Ignoring " +
                       _getWeightInfo (aNewRelation, sRelationCostAttr) +
                       " because it introduces a cycle!");
        ret.removeRelation (aNewRelation);
      }
      else
      {
        if (GlobalDebug.isDebugMode ())
          LOGGER.info ("Added " + _getWeightInfo (aNewRelation, sRelationCostAttr) + "!");
        nTotalWeight += nWeight;
        nRemainingRelations--;
        if (nRemainingRelations == 0)
          break;
      }
    }

    if (GlobalDebug.isDebugMode ())
      LOGGER.info ("Having a total weight of " + nTotalWeight);

    return new Kruskal.Result (ret, nTotalWeight);
  }
}
