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
package com.helger.collection.map;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.style.OverrideOnDemand;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.collection.commons.CommonsLinkedHashMap;
import com.helger.collection.commons.MapEntry;

/**
 * Soft {@link HashMap} implementation based on
 * http://www.javaspecialists.eu/archive/Issue015.html<br>
 * The <code>entrySet</code> implementation is from <code>org.hypergraphdb.util</code><br>
 * Note: {@link SoftLinkedHashMap} is <b>NOT</b> serializable!<br>
 * See {@link AbstractSoftMap} for the thread safety details. Attention: the internal map uses
 * access order, so every read reorders the entries - that's why even {@link #get(Object)} requires
 * the internal write lock.
 *
 * @author Philip Helger
 * @param <K>
 *        Key type
 * @param <V>
 *        Value type
 */
@ThreadSafe
public class SoftLinkedHashMap <K, V> extends AbstractSoftMap <K, V>
{
  private final int m_nMaxSize;

  @NotThreadSafe
  private static class InternalLinkedHashMap <K, V> extends CommonsLinkedHashMap <K, SoftValue <K, V>>
  {
    // Note: 0.75f is the same as HashMap.DEFAULT_LOAD_FACTOR
    private static final float DEFAULT_LOAD_FACTOR = 0.75f;

    private transient Predicate <? super Map.Entry <K, V>> m_aFilter;

    /**
     * Constructor.
     *
     * @param nMaxSize
     *        The maximum number of elements. Must be &gt; 0.
     */
    public InternalLinkedHashMap (@Nonnegative final int nMaxSize)
    {
      super (nMaxSize, DEFAULT_LOAD_FACTOR, true);
    }

    @Override
    protected final boolean removeEldestEntry (final Map.@NonNull Entry <K, SoftValue <K, V>> aEldest)
    {
      final Map.Entry <K, V> aEntry = new MapEntry <> (aEldest.getKey (), aEldest.getValue ().get ());
      return m_aFilter.test (aEntry);
    }

    @Override
    public boolean equals (final Object o)
    {
      if (o == this)
        return true;
      if (o == null || !getClass ().equals (o.getClass ()))
        return false;
      return super.equals (o);
    }

    @Override
    public int hashCode ()
    {
      return super.hashCode ();
    }
  }

  /**
   * Constructor.
   *
   * @param nMaxSize
   *        The maximum number of elements to keep. Must be &gt; 0.
   */
  public SoftLinkedHashMap (@Nonnegative final int nMaxSize)
  {
    super (new InternalLinkedHashMap <> (nMaxSize));
    m_nMaxSize = nMaxSize;
    // Must be set explicitly for dependency handling
    ((InternalLinkedHashMap <K, V>) m_aSrcMap).m_aFilter = aEldest -> {
      // Use the source map size directly: put() already drained the reference queue, and
      // removeEldestEntry must not modify the map (LinkedHashMap contract)
      final int nSize = m_aSrcMap.size ();
      if (nSize <= m_nMaxSize)
      {
        // No need to remove anything
        return false;
      }

      // Invoke protected method
      SoftLinkedHashMap.this.onRemoveEldestEntry (nSize, aEldest);
      return true;
    };
  }

  /**
   * @return The maximum number of elements that can reside inside this object. Never &lt; 0.
   */
  @Nonnegative
  public final int getMaxSize ()
  {
    return m_nMaxSize;
  }

  /**
   * Protected method that is invoked every time the oldest entry is removed. Note: this method is
   * invoked while the internal write lock is held.
   *
   * @param nSize
   *        Current size of the map. Always &ge; 0.
   * @param aEldest
   *        The map entry that is removed. Never <code>null</code>.
   */
  @OverrideOnDemand
  protected void onRemoveEldestEntry (@Nonnegative final int nSize, final Map.@NonNull Entry <K, V> aEldest)
  {}

  /** {@inheritDoc} */
  @NonNull
  @ReturnsMutableCopy
  public SoftLinkedHashMap <K, V> getClone ()
  {
    final SoftLinkedHashMap <K, V> ret = new SoftLinkedHashMap <> (m_nMaxSize);
    // No external lock needed (and a read lock would deadlock): the iterator works on a snapshot
    // that is created under the internal write lock
    ret.putAll (this);
    return ret;
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (!super.equals (o))
      return false;
    final SoftLinkedHashMap <?, ?> rhs = (SoftLinkedHashMap <?, ?>) o;
    return m_nMaxSize == rhs.m_nMaxSize;
  }

  @Override
  public int hashCode ()
  {
    return HashCodeGenerator.getDerived (super.hashCode ()).append (m_nMaxSize).getHashCode ();
  }
}
