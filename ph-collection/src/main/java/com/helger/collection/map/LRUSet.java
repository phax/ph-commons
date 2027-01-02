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

import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.OverrideOnDemand;
import com.helger.annotation.style.UseDirectEqualsAndHashCode;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.collection.commons.ICommonsOrderedSet;

/**
 * A special ordered set, that has an upper limit of contained elements. It is therefore a "Last
 * Recently Used" cache.<br>
 * The underlying data structure is a {@link LRUMap} map.
 *
 * @author Philip Helger
 * @param <ELEMENTTYPE>
 *        Element type
 */
@NotThreadSafe
@UseDirectEqualsAndHashCode
public class LRUSet <ELEMENTTYPE> extends AbstractSet <ELEMENTTYPE> implements ICommonsOrderedSet <ELEMENTTYPE>
{
  @UseDirectEqualsAndHashCode
  @NotThreadSafe
  private final class LRUCacheMap extends LRUMap <ELEMENTTYPE, Boolean>
  {
    LRUCacheMap (@Nonnegative final int nMaxSize)
    {
      super (nMaxSize);
    }

    LRUCacheMap (@NonNull final LRUCacheMap rhs)
    {
      super (rhs);
    }

    @Override
    protected void onRemoveEldestEntry (@Nonnegative final int nSize,
                                        final Map.@NonNull Entry <ELEMENTTYPE, Boolean> aEldest)
    {
      LRUSet.this.onRemoveEldestEntry (nSize, aEldest.getKey ());
    }
  }

  private final LRUCacheMap m_aMap;

  /**
   * Constructor.
   *
   * @param nMaxSize
   *        The maximum number of elements to keep in this set. Must be &gt; 0.
   */
  public LRUSet (@Nonnegative final int nMaxSize)
  {
    m_aMap = new LRUCacheMap (nMaxSize);
  }

  /**
   * Copy constructor.
   *
   * @param rhs
   *        The set to copy from. May not be <code>null</code>.
   */
  public LRUSet (@Nonnegative final LRUSet <ELEMENTTYPE> rhs)
  {
    m_aMap = new LRUCacheMap (rhs.m_aMap);
  }

  /**
   * @return A mutable copy of this set. Never <code>null</code>.
   */
  @NonNull
  public LRUSet <ELEMENTTYPE> getClone ()
  {
    return new LRUSet <> (this);
  }

  /**
   * Protected method that is invoked every time an element is removed from the cache, because the
   * maximum size is exceeded.
   *
   * @param nSize
   *        Current size of the map. Always &ge; 0.
   * @param aEldest
   *        The entry that is to be removed. Never <code>null</code>.
   */
  @OverrideOnDemand
  protected void onRemoveEldestEntry (@Nonnegative final int nSize, @NonNull final ELEMENTTYPE aEldest)
  {}

  /**
   * @return The maximum number of elements that can reside in this cache.
   */
  @Nonnegative
  public final int getMaxSize ()
  {
    return m_aMap.getMaxSize ();
  }

  @Override
  public boolean add (@Nullable final ELEMENTTYPE aItem)
  {
    if (contains (aItem))
      return false;
    m_aMap.put (aItem, Boolean.TRUE);
    return true;
  }

  @Override
  @NonNull
  public Iterator <ELEMENTTYPE> iterator ()
  {
    return m_aMap.keySet ().iterator ();
  }

  @Override
  @Nonnegative
  public int size ()
  {
    return m_aMap.size ();
  }

  @Override
  public boolean isEmpty ()
  {
    return m_aMap.isEmpty ();
  }

  @Override
  public boolean contains (@Nullable final Object aItem)
  {
    // Does not change the access order
    return m_aMap.containsKey (aItem);
  }

  @Override
  public boolean remove (@Nullable final Object aItem)
  {
    // The values are always Boolean.TRUE, so null means "not contained"
    return m_aMap.remove (aItem) != null;
  }

  @Override
  public void clear ()
  {
    m_aMap.clear ();
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final LRUSet <?> rhs = (LRUSet <?>) o;
    return m_aMap.equals (rhs.m_aMap);
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).append (m_aMap).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Map", m_aMap).getToString ();
  }
}
