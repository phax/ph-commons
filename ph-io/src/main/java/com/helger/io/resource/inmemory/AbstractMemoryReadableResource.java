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
package com.helger.io.resource.inmemory;

import java.io.File;
import java.net.URL;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.UnsupportedOperation;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.io.resource.IReadableResource;

/**
 * Abstract base class for an {@link IReadableResource} that is not really a resource but where the
 * API does not offer alternatives. These resources cannot be converted to a file or to a URL.
 *
 * @author Philip Helger
 */
@NotThreadSafe ("The path is modifiable without synchronisation")
public abstract class AbstractMemoryReadableResource implements IMemoryReadableResource
{
  private final String m_sResourceID;
  private String m_sPath = "";

  /**
   * Constructor.
   *
   * @param sResourceID
   *        The mandatory resource ID, used as the cache key. May neither be <code>null</code> nor
   *        empty.
   */
  protected AbstractMemoryReadableResource (@NonNull @Nonempty final String sResourceID)
  {
    m_sResourceID = ValueEnforcer.notEmpty (sResourceID, "ResourceID");
  }

  /**
   * @return The resource ID as provided in the constructor. Neither <code>null</code> nor empty.
   */
  @NonNull
  @Nonempty
  public final String getResourceID ()
  {
    return m_sResourceID;
  }

  /**
   * {@inheritDoc}
   */
  @NonNull
  public String getPath ()
  {
    return m_sPath;
  }

  /**
   * Set the path of this in-memory resource.
   *
   * @param sPath
   *        The path to set. May not be <code>null</code>.
   */
  public void setPath (@NonNull final String sPath)
  {
    ValueEnforcer.notNull (sPath, "Path");
    m_sPath = sPath;
  }

  /**
   * @return Always <code>null</code> since in-memory resources cannot be represented as a URL.
   */
  @Nullable
  public URL getAsURL ()
  {
    return null;
  }

  /**
   * @return Always <code>null</code> since in-memory resources cannot be represented as a file.
   */
  @Nullable
  public File getAsFile ()
  {
    return null;
  }

  /**
   * @return Always <code>true</code> since in-memory resources always exist.
   */
  public boolean exists ()
  {
    return true;
  }

  /**
   * {@inheritDoc}
   */
  @NonNull
  @UnsupportedOperation
  public IReadableResource getReadableCloneForPath (@NonNull final String sPath)
  {
    throw new UnsupportedOperationException ("Cannot clone in-memory resource '" +
                                             m_sResourceID +
                                             "' for path '" +
                                             sPath +
                                             "'");
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("ResourceID", m_sResourceID).append ("Path", m_sPath).getToString ();
  }
}
