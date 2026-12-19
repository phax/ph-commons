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
package com.helger.collection.iterator;

import java.util.Iterator;
import java.util.NoSuchElementException;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.collection.base.EmptyIterator;

/**
 * A specific enumeration iterating over two consecutive enumerations.
 *
 * @author Philip Helger
 * @param <ELEMENTTYPE>
 *        The type to be enumerated
 */
@NotThreadSafe
public final class CombinedIterator <ELEMENTTYPE> implements Iterator <ELEMENTTYPE>
{
  private final Iterator <? extends ELEMENTTYPE> m_aIter1;
  private final Iterator <? extends ELEMENTTYPE> m_aIter2;
  private boolean m_bFirstIter;
  // The iterator that returned the last element
  private Iterator <? extends ELEMENTTYPE> m_aLastIter;

  /**
   * Constructor.
   *
   * @param aIter1
   *        First iterator. May be <code>null</code>.
   * @param aIter2
   *        Second iterator. May be <code>null</code>.
   */
  public CombinedIterator (@Nullable final Iterator <? extends ELEMENTTYPE> aIter1,
                           @Nullable final Iterator <? extends ELEMENTTYPE> aIter2)
  {
    m_aIter1 = aIter1;
    m_aIter2 = aIter2;
    m_bFirstIter = aIter1 != null;
  }

  /** {@inheritDoc} */
  public boolean hasNext ()
  {
    boolean ret = false;
    if (m_bFirstIter)
    {
      ret = m_aIter1.hasNext ();
      if (!ret)
        m_bFirstIter = false;
    }
    if (!m_bFirstIter)
      ret = m_aIter2 != null && m_aIter2.hasNext ();
    return ret;
  }

  /**
   * {@inheritDoc}
   */
  @Nullable
  public ELEMENTTYPE next ()
  {
    if (m_bFirstIter && !m_aIter1.hasNext ())
      m_bFirstIter = false;
    if (m_bFirstIter)
    {
      final ELEMENTTYPE ret = m_aIter1.next ();
      m_aLastIter = m_aIter1;
      return ret;
    }
    if (m_aIter2 == null)
      throw new NoSuchElementException ();
    final ELEMENTTYPE ret = m_aIter2.next ();
    m_aLastIter = m_aIter2;
    return ret;
  }

  /**
   * Removes the last element from the iterator that returned it.
   *
   * @throws IllegalStateException
   *         if {@link #next()} was not yet called
   */
  @Override
  public void remove ()
  {
    if (m_aLastIter == null)
      throw new IllegalStateException ("next was not yet called");
    m_aLastIter.remove ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Iter1", m_aIter1).append ("Iter2", m_aIter2).getToString ();
  }

  /**
   * Factory method to create a combined iterator, handling <code>null</code> iterators gracefully.
   *
   * @param <ELEMENTTYPE>
   *        The element type
   * @param aIter1
   *        First iterator. May be <code>null</code>.
   * @param aIter2
   *        Second iterator. May be <code>null</code>.
   * @return A non-<code>null</code> iterator combining both inputs.
   */
  @NonNull
  public static <ELEMENTTYPE> Iterator <ELEMENTTYPE> create (@Nullable final Iterator <ELEMENTTYPE> aIter1,
                                                             @Nullable final Iterator <ELEMENTTYPE> aIter2)
  {
    if (aIter1 == null && aIter2 == null)
      return new EmptyIterator <> ();
    if (aIter1 == null)
      return aIter2;
    if (aIter2 == null)
      return aIter1;
    return new CombinedIterator <> (aIter1, aIter2);
  }
}
