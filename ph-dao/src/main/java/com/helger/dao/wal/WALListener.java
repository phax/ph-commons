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
package com.helger.dao.wal;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.GuardedBy;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.style.UsedViaReflection;
import com.helger.base.concurrent.BasicThreadFactory;
import com.helger.base.concurrent.ExecutorServiceHelper;
import com.helger.collection.commons.CommonsHashMap;
import com.helger.collection.commons.CommonsHashSet;
import com.helger.collection.commons.ICommonsMap;
import com.helger.collection.commons.ICommonsSet;
import com.helger.scope.IScope;
import com.helger.scope.singleton.AbstractGlobalSingleton;

/**
 * The global write ahead logging manager that schedules future writings of a DAO.
 *
 * @author Philip Helger
 */
@ThreadSafe
public final class WALListener extends AbstractGlobalSingleton
{
  /**
   * A single scheduled action consisting of the scheduled {@link Future} as well as the original
   * {@link Runnable} for rescheduling upon shutdown.
   *
   * @author Philip Helger
   */
  @Immutable
  private static final class WALItem
  {
    private final ScheduledFuture <?> m_aFuture;
    private final Runnable m_aRunnable;

    /**
     * Constructor.
     *
     * @param aFuture
     *        The scheduled future associated with this WAL item. May not be <code>null</code>.
     * @param aRunnable
     *        The runnable to be executed. May not be <code>null</code>.
     */
    public WALItem (@NonNull final ScheduledFuture <?> aFuture, @NonNull final Runnable aRunnable)
    {
      m_aFuture = aFuture;
      m_aRunnable = aRunnable;
    }
  }

  private static final Logger LOGGER = LoggerFactory.getLogger (WALListener.class);

  // custom ThreadFactory to give the baby a name
  private final ScheduledExecutorService m_aES = Executors.newSingleThreadScheduledExecutor (BasicThreadFactory.builder ()
                                                                                                               .namingPattern ("WAL-Listener-%d")
                                                                                                               .build ());
  @GuardedBy ("m_aRWLock")
  private final ICommonsSet <String> m_aWaitingDAOs = new CommonsHashSet <> ();
  @GuardedBy ("m_aRWLock")
  private final ICommonsMap <String, WALListener.WALItem> m_aScheduledItems = new CommonsHashMap <> ();

  /**
   * Constructor
   *
   * @deprecated Called via reflection - don't call it yourself
   */
  @Deprecated (forRemoval = false)
  @UsedViaReflection
  public WALListener ()
  {}

  /**
   * @return The global singleton instance of this class. Never <code>null</code>.
   */
  @NonNull
  public static WALListener getInstance ()
  {
    return getGlobalSingleton (WALListener.class);
  }

  @Override
  protected void onDestroy (@NonNull final IScope aScopeInDestruction)
  {
    m_aRWLock.writeLocked (() -> {
      // Reschedule all existing scheduled items to run now
      for (final Map.Entry <String, WALListener.WALItem> aEntry : m_aScheduledItems.entrySet ())
      {
        final WALListener.WALItem aItem = aEntry.getValue ();
        if (aItem.m_aFuture.cancel (false))
        {
          // reschedule to perform it now
          m_aES.submit (aItem.m_aRunnable);
          LOGGER.info ("Rescheduled DAO writing for " + aEntry.getKey () + " to happen now");
        }
        else
          LOGGER.info ("Cannot reschedule DAO writing for " + aEntry.getKey () + " because it is already running");
      }
      // ensure all are cleared
      m_aScheduledItems.clear ();
    });

    final int nRemaining = m_aRWLock.readLockedInt (() -> m_aWaitingDAOs.size ());
    if (nRemaining > 0)
      LOGGER.info ("Waiting for all remaining " + nRemaining + " DAO writing to be finalized");
    else
      if (LOGGER.isDebugEnabled ())
        LOGGER.debug ("Shutting down the ExecutorService");

    // Wait until all tasks finished
    ExecutorServiceHelper.shutdownAndWaitUntilAllTasksAreFinished (m_aES);

    if (LOGGER.isDebugEnabled ())
      LOGGER.info ("All DAO writing is now finalized");
  }

  /**
   * This is the main method for registration of later writing.
   *
   * @param aDAO
   *        The DAO to be written
   * @param sWALFilename
   *        The filename of the WAL file for later deletion (in case the filename changes over
   *        time).
   * @param aWaitingWime
   *        The time to wait, until the file is physically written. May not be <code>null</code>.
   */
  public void registerForLaterWriting (@NonNull final AbstractWALDAO <?> aDAO,
                                       @NonNull final String sWALFilename,
                                       @NonNull final Duration aWaitingWime)
  {
    // In case many DAOs of the same class exist, the filename is also added
    final String sKey = aDAO.getClass ().getName () + "::" + sWALFilename;

    // Check if the passed DAO is already scheduled for writing
    final boolean bDoScheduleForWriting = m_aRWLock.writeLockedBoolean (() -> m_aWaitingDAOs.add (sKey));

    if (bDoScheduleForWriting)
    {
      // We need to schedule it now
      if (LOGGER.isDebugEnabled ())
        LOGGER.debug ("Now scheduling writing for DAO " + sKey);

      // What should be executed upon writing
      final Runnable r = () -> {
        // Use DAO lock!
        aDAO.internalWriteLocked (() -> {
          // Main DAO writing
          aDAO._writeToFileAndResetPendingChanges ("ScheduledWriter.run");
          // Delete the WAL file
          aDAO._deleteWALFileAfterProcessing (sWALFilename);

          if (LOGGER.isDebugEnabled ())
            LOGGER.debug ("Finished scheduled writing for DAO " + sKey);
        });

        // Remove from the internal set so that another job will be
        // scheduled for the same DAO
        // Do this after the writing to the file
        m_aRWLock.writeLocked (() -> {
          // Remove from the overall set as well as from the scheduled items
          m_aWaitingDAOs.remove (sKey);
          m_aScheduledItems.remove (sKey);
        });
      };

      try
      {
        // Schedule exactly once in the specified waiting time
        final ScheduledFuture <?> aFuture = m_aES.schedule (r, aWaitingWime.toMillis (), TimeUnit.MILLISECONDS);

        // Remember the scheduled item and the runnable so that the task can
        // be rescheduled upon shutdown.
        m_aRWLock.writeLocked (() -> m_aScheduledItems.put (sKey, new WALItem (aFuture, r)));
      }
      catch (final RejectedExecutionException ex)
      {
        LOGGER.error ("Failed to schedule task - most likely because the ExecutorService is already shutting down. Running it now.",
                      ex);
        // Run task now to avoid it is lost
        r.run ();
      }
    }
    else
    {
      // writing of the passed DAO is already scheduled and no further
      // action is necessary
      if (LOGGER.isDebugEnabled ())
        LOGGER.debug ("No need to schedule writing of DAO " + sKey + " because it is already scheduled");
    }
  }
}
