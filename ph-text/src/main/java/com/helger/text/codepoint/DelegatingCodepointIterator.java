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
package com.helger.text.codepoint;

import java.util.function.IntPredicate;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.enforce.ValueEnforcer;

/**
 * Base implementation of a CodepointIterator that filters the output of another
 * {@link ICodepointIterator}
 *
 * @author Apache Abdera
 */
@NotThreadSafe
public class DelegatingCodepointIterator implements ICodepointIterator
{
  private final AbstractCodepointIterator m_aInternal;

  protected DelegatingCodepointIterator (@NonNull final AbstractCodepointIterator aInternal)
  {
    m_aInternal = ValueEnforcer.notNull (aInternal, "Internal");
  }

  /**
   * @return The internal iterator being delegated to. Never <code>null</code>.
   */
  @NonNull
  public AbstractCodepointIterator getInternalIterator ()
  {
    return m_aInternal;
  }

  protected char get ()
  {
    return m_aInternal.get ();
  }

  protected char get (final int index)
  {
    return m_aInternal.get (index);
  }

  @Override
  public boolean hasNext ()
  {
    return m_aInternal.hasNext ();
  }

  /**
   * {@inheritDoc}
   */
  public int lastPosition ()
  {
    return m_aInternal.lastPosition ();
  }

  /**
   * {@inheritDoc}
   */
  public boolean isHigh (final int index)
  {
    return m_aInternal.isHigh (index);
  }

  /**
   * {@inheritDoc}
   */
  public boolean isLow (final int index)
  {
    return m_aInternal.isLow (index);
  }

  /**
   * {@inheritDoc}
   */
  public int limit ()
  {
    return m_aInternal.limit ();
  }

  /**
   * {@inheritDoc}
   */
  @Nullable
  public Codepoint next ()
  {
    return m_aInternal.next ();
  }

  /**
   * {@inheritDoc}
   */
  public char @Nullable [] nextChars ()
  {
    return m_aInternal.nextChars ();
  }

  /**
   * {@inheritDoc}
   */
  @Nullable
  public Codepoint peek ()
  {
    return m_aInternal.peek ();
  }

  /**
   * {@inheritDoc}
   */
  @Nullable
  public Codepoint peek (final int index)
  {
    return m_aInternal.peek (index);
  }

  /**
   * {@inheritDoc}
   */
  public char @Nullable [] peekChars ()
  {
    return m_aInternal.peekChars ();
  }

  /**
   * {@inheritDoc}
   */
  public int position ()
  {
    return m_aInternal.position ();
  }

  /**
   * {@inheritDoc}
   */
  public int remaining ()
  {
    return m_aInternal.remaining ();
  }

  /**
   * {@inheritDoc}
   */
  public void position (final int position)
  {
    m_aInternal.position (position);
  }

  @Override
  public void remove ()
  {
    m_aInternal.remove ();
  }

  @Override
  @NonNull
  public CodepointIteratorRestricted restrict (@NonNull final IntPredicate aFilter)
  {
    return m_aInternal.restrict (aFilter);
  }

  @Override
  @NonNull
  public CodepointIteratorRestricted restrict (@NonNull final IntPredicate aFilter, final boolean bScanning)
  {
    return m_aInternal.restrict (aFilter, bScanning);
  }

  /**
   * {@inheritDoc}
   */
  @NonNull
  public CodepointIteratorRestricted restrict (@NonNull final IntPredicate aFilter,
                                               final boolean bScanning,
                                               final boolean bInvert)
  {
    return m_aInternal.restrict (aFilter, bScanning, bInvert);
  }
}
