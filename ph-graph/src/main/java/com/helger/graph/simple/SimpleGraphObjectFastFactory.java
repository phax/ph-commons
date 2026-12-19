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
package com.helger.graph.simple;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.graph.IMutableGraphNode;
import com.helger.graph.IMutableGraphObjectFactory;
import com.helger.graph.IMutableGraphRelation;
import com.helger.graph.impl.GraphNodeFast;
import com.helger.graph.impl.GraphRelationFast;

/**
 * Default implementation of the {@link IMutableGraphObjectFactory} with {@link GraphNodeFast} and
 * {@link GraphRelationFast}.
 *
 * @author Philip Helger
 */
@Immutable
public class SimpleGraphObjectFastFactory implements IMutableGraphObjectFactory
{
  /** {@inheritDoc} */
  @NonNull
  public IMutableGraphNode createNode ()
  {
    return new GraphNodeFast ();
  }

  /** {@inheritDoc} */
  @NonNull
  public IMutableGraphNode createNode (@Nullable final String sID)
  {
    return new GraphNodeFast (sID);
  }

  /** {@inheritDoc} */
  @NonNull
  public IMutableGraphRelation createRelation (@NonNull final IMutableGraphNode aFrom,
                                               @NonNull final IMutableGraphNode aTo)
  {
    return new GraphRelationFast (aFrom, aTo);
  }

  /** {@inheritDoc} */
  @NonNull
  public IMutableGraphRelation createRelation (@Nullable final String sID,
                                               @NonNull final IMutableGraphNode aFrom,
                                               @NonNull final IMutableGraphNode aTo)
  {
    return new GraphRelationFast (sID, aFrom, aTo);
  }
}
