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
package com.helger.collection.hierarchy.visit;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.OverridingMethodsMustInvokeSuper;
import com.helger.annotation.concurrent.NotThreadSafe;

/**
 * The default implementation of the {@link IHierarchyVisitorCallback} interface doing nothing
 * except counting levels.
 *
 * @author Philip Helger
 * @param <DATATYPE>
 *        The type of object in the hierarchy to be iterated
 */
@NotThreadSafe
public class DefaultHierarchyVisitorCallback <DATATYPE> implements IHierarchyVisitorCallback <DATATYPE>
{
  private int m_nLevel;

  /**
   * Constructor using an initial level of 0.
   */
  public DefaultHierarchyVisitorCallback ()
  {
    this (0);
  }

  /**
   * Constructor with a custom initial level.
   *
   * @param nInitialLevel
   *        The initial hierarchy level to start counting from.
   */
  public DefaultHierarchyVisitorCallback (final int nInitialLevel)
  {
    m_nLevel = nInitialLevel;
  }

  /**
   * @return The current hierarchy level. Always &ge; 0.
   */
  @Nonnegative
  public int getLevel ()
  {
    return m_nLevel;
  }

  @Override
  @OverridingMethodsMustInvokeSuper
  public void onLevelDown ()
  {
    ++m_nLevel;
  }

  @Override
  @OverridingMethodsMustInvokeSuper
  public void onLevelUp ()
  {
    --m_nLevel;
  }

  /** {@inheritDoc} */
  @NonNull
  public EHierarchyVisitorReturn onItemBeforeChildren (final DATATYPE aItem)
  {
    // Always continue
    return EHierarchyVisitorReturn.CONTINUE;
  }

  /** {@inheritDoc} */
  @NonNull
  public EHierarchyVisitorReturn onItemAfterChildren (final DATATYPE aItem)
  {
    // Always continue
    return EHierarchyVisitorReturn.CONTINUE;
  }
}
