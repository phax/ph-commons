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
package com.helger.io.resource.wrapped;

import java.io.File;
import java.io.OutputStream;
import java.net.URL;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.io.resource.IWritableResource;

/**
 * A wrapper around a writable resource for {@link OutputStream} manipulation .
 *
 * @author Philip Helger
 */
@Immutable
public abstract class AbstractWrappedWritableResource implements IWrappedWritableResource
{
  private final IWritableResource m_aBaseResource;

  protected AbstractWrappedWritableResource (@NonNull final IWritableResource aBaseResource)
  {
    m_aBaseResource = ValueEnforcer.notNull (aBaseResource, "BaseResource");
  }

  /**
   * {@inheritDoc}
   */
  @NonNull
  public IWritableResource getWrappedWritableResource ()
  {
    return m_aBaseResource;
  }

  /**
   * {@inheritDoc}
   */
  @NonNull
  public String getResourceID ()
  {
    return m_aBaseResource.getResourceID ();
  }

  /**
   * {@inheritDoc}
   */
  @NonNull
  public String getPath ()
  {
    return m_aBaseResource.getPath ();
  }

  /**
   * {@inheritDoc}
   */
  public boolean exists ()
  {
    return m_aBaseResource.exists ();
  }

  /**
   * {@inheritDoc}
   */
  @Nullable
  public URL getAsURL ()
  {
    return m_aBaseResource.getAsURL ();
  }

  /**
   * {@inheritDoc}
   */
  @Nullable
  public File getAsFile ()
  {
    return m_aBaseResource.getAsFile ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("BaseResource", m_aBaseResource).getToString ();
  }
}
