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
package com.helger.statistics.impl;

import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.CheckForSigned;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.GuardedBy;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.CGlobal;
import com.helger.base.concurrent.SimpleReadWriteLock;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.collection.commons.CommonsHashMap;
import com.helger.collection.commons.ICommonsMap;
import com.helger.collection.commons.ICommonsSet;
import com.helger.statistics.api.IStatisticsHandlerKeyedNumeric;

/**
 * Abstract base class for a keyed numeric statistic handler
 *
 * @author Philip Helger
 */
@ThreadSafe
public abstract class AbstractStatisticsHandlerKeyedNumeric implements IStatisticsHandlerKeyedNumeric
{
  @NotThreadSafe
  private static final class Value
  {
    @GuardedBy ("m_aRWLock")
    private int m_nInvocationCount;
    @GuardedBy ("m_aRWLock")
    private long m_nMin;
    @GuardedBy ("m_aRWLock")
    private long m_nMax;
    @GuardedBy ("m_aRWLock")
    private long m_nSum;
    // Only non-null if "m_nSum" overflowed at least once
    @GuardedBy ("m_aRWLock")
    private BigInteger m_aSumOverflow;

    /**
     * Constructor with an initial value.
     *
     * @param nValue
     *        The initial value.
     */
    public Value (final long nValue)
    {
      m_nInvocationCount = 1;
      m_nMin = nValue;
      m_nMax = nValue;
      m_nSum = nValue;
    }

    /**
     * Add a new value to the statistics.
     *
     * @param nValue
     *        The value to add.
     */
    public void add (final long nValue)
    {
      m_nInvocationCount++;
      if (nValue < m_nMin)
        m_nMin = nValue;
      if (nValue > m_nMax)
        m_nMax = nValue;
      if (m_aSumOverflow != null)
        m_aSumOverflow = m_aSumOverflow.add (BigInteger.valueOf (nValue));
      else
        try
        {
          // This is the common case, and it creates no object at all
          m_nSum = Math.addExact (m_nSum, nValue);
        }
        catch (final ArithmeticException ex)
        {
          // Happens at most once per key
          m_aSumOverflow = BigInteger.valueOf (m_nSum).add (BigInteger.valueOf (nValue));
        }
    }

    /**
     * @return The number of times a value was recorded. Always &ge; 0.
     */
    @Nonnegative
    public int getInvocationCount ()
    {
      return m_nInvocationCount;
    }

    /**
     * @return The minimum value recorded.
     */
    @CheckForSigned
    public long getMin ()
    {
      return m_nMin;
    }

    /**
     * @return The maximum value recorded.
     */
    @CheckForSigned
    public long getMax ()
    {
      return m_nMax;
    }

    /**
     * @return The sum of all recorded values. Never <code>null</code>.
     */
    @NonNull
    public BigInteger getSum ()
    {
      return m_aSumOverflow != null ? m_aSumOverflow : BigInteger.valueOf (m_nSum);
    }

    /**
     * @return The average of all recorded values (sum / invocation count).
     */
    @CheckForSigned
    public long getAverage ()
    {
      if (m_aSumOverflow != null)
        return m_aSumOverflow.divide (BigInteger.valueOf (m_nInvocationCount)).longValue ();
      return m_nSum / m_nInvocationCount;
    }

    @Override
    public String toString ()
    {
      // No object ID needed for toString
      return new ToStringGenerator (null).append ("Invocations", m_nInvocationCount)
                                         .append ("Min", m_nMin)
                                         .append ("Max", m_nMax)
                                         .append ("Sum", getSum ())
                                         .getToString ();
    }
  }

  private final SimpleReadWriteLock m_aRWLock = new SimpleReadWriteLock ();
  private final AtomicInteger m_aInvocationCount = new AtomicInteger (0);
  @GuardedBy ("m_aRWLock")
  private final ICommonsMap <String, Value> m_aMap = new CommonsHashMap <> ();

  /** {@inheritDoc} */
  @Nonnegative
  public final int getInvocationCount ()
  {
    return m_aInvocationCount.get ();
  }

  /** {@inheritDoc} */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsSet <String> getAllKeys ()
  {
    return m_aRWLock.readLockedGet (m_aMap::copyOfKeySet);
  }

  protected final void addValue (@Nullable final String sKey, final long nValue)
  {
    m_aInvocationCount.incrementAndGet ();

    // Better performance when done manually
    m_aRWLock.writeLock ().lock ();
    try
    {
      final Value aValue = m_aMap.get (sKey);
      if (aValue == null)
        m_aMap.put (sKey, new Value (nValue));
      else
        aValue.add (nValue);
    }
    finally
    {
      m_aRWLock.writeLock ().unlock ();
    }
  }

  /** {@inheritDoc} */
  @CheckForSigned
  public final int getInvocationCount (@Nullable final String sKey)
  {
    return m_aRWLock.readLockedInt (() -> {
      final Value aValue = m_aMap.get (sKey);
      return aValue == null ? CGlobal.ILLEGAL_UINT : aValue.getInvocationCount ();
    });
  }

  /** {@inheritDoc} */
  @Nullable
  public final BigInteger getSum (@Nullable final String sKey)
  {
    return m_aRWLock.readLockedGet (() -> {
      final Value aValue = m_aMap.get (sKey);
      return aValue == null ? null : aValue.getSum ();
    });
  }

  /** {@inheritDoc} */
  @CheckForSigned
  public final long getMin (@Nullable final String sKey)
  {
    return m_aRWLock.readLockedLong (() -> {
      final Value aValue = m_aMap.get (sKey);
      return aValue == null ? CGlobal.ILLEGAL_ULONG : aValue.getMin ();
    });
  }

  /** {@inheritDoc} */
  @CheckForSigned
  public final long getAverage (@Nullable final String sKey)
  {
    return m_aRWLock.readLockedLong (() -> {
      final Value aValue = m_aMap.get (sKey);
      return aValue == null ? CGlobal.ILLEGAL_ULONG : aValue.getAverage ();
    });
  }

  /** {@inheritDoc} */
  @CheckForSigned
  public long getMax (@Nullable final String sKey)
  {
    return m_aRWLock.readLockedLong (() -> {
      final Value aValue = m_aMap.get (sKey);
      return aValue == null ? CGlobal.ILLEGAL_ULONG : aValue.getMax ();
    });
  }
}
