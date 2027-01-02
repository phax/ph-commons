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
package com.helger.commons.deadlock;

import java.util.Timer;
import java.util.TimerTask;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.CGlobal;
import com.helger.base.state.EChange;
import com.helger.base.state.IStoppable;

/**
 * A dead lock detection timer that checks for dead locks in a certain interval. Uses
 * {@link ThreadDeadlockDetector} internally.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class ThreadDeadlockDetectionTimer extends ThreadDeadlockDetector implements IStoppable
{
  @NotThreadSafe
  private final class DetectorTimerTask extends TimerTask
  {
    @Override
    public void run ()
    {
      try
      {
        ThreadDeadlockDetectionTimer.this.findDeadlockedThreads ();
      }
      catch (final RuntimeException ex)
      {
        // Catch, so that the timer thread is not terminated
        LOGGER.error ("Error checking for deadlocked threads", ex);
      }
    }
  }

  /**
   * The number of milliseconds between checking for deadlocks. It may be expensive to check for
   * deadlocks, and it is not critical to know so quickly.
   */
  public static final long DEFAULT_DEADLOCK_CHECK_PERIOD = 10 * CGlobal.MILLISECONDS_PER_SECOND;
  public static final long INITIAL_DELAY_MS = 10;
  private static final Logger LOGGER = LoggerFactory.getLogger (ThreadDeadlockDetectionTimer.class);

  private final TimerTask m_aTimerTask;
  private final Timer m_aThreadCheck = new Timer ("ThreadDeadlockDetector", true);

  /**
   * Constructor using the {@link #DEFAULT_DEADLOCK_CHECK_PERIOD} as the check interval.
   */
  public ThreadDeadlockDetectionTimer ()
  {
    this (DEFAULT_DEADLOCK_CHECK_PERIOD);
  }

  /**
   * Constructor with a custom deadlock check period.
   *
   * @param nDeadlockCheckPeriod
   *        The number of milliseconds between checks. Must be &gt; 0.
   */
  public ThreadDeadlockDetectionTimer (@Nonnegative final long nDeadlockCheckPeriod)
  {
    m_aTimerTask = new DetectorTimerTask ();
    m_aThreadCheck.schedule (m_aTimerTask, INITIAL_DELAY_MS, nDeadlockCheckPeriod);
    LOGGER.info ("Deadlock detector started!");
  }

  /**
   * Stop the deadlock detection task
   *
   * @return {@link EChange}
   */
  @NonNull
  public EChange stop ()
  {
    if (!m_aTimerTask.cancel ())
      return EChange.UNCHANGED;
    // Terminate the timer thread as well
    m_aThreadCheck.cancel ();
    LOGGER.info ("Deadlock detector stopped!");
    return EChange.CHANGED;
  }
}
