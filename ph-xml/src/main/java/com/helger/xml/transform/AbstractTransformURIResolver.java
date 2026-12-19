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
package com.helger.xml.transform;

import javax.xml.transform.Source;
import javax.xml.transform.TransformerException;
import javax.xml.transform.URIResolver;

import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.tostring.ToStringGenerator;

/**
 * Abstract base implementation of the {@link URIResolver} interface.
 *
 * @author Philip Helger
 */
@Immutable
public abstract class AbstractTransformURIResolver implements URIResolver
{
  private final URIResolver m_aWrappedURIResolver;

  protected AbstractTransformURIResolver ()
  {
    this (null);
  }

  protected AbstractTransformURIResolver (@Nullable final URIResolver aWrappedURIResolver)
  {
    m_aWrappedURIResolver = aWrappedURIResolver;
  }

  /**
   * @return The wrapped {@link URIResolver}. May be <code>null</code>.
   */
  @Nullable
  public final URIResolver getWrappedURIResolver ()
  {
    return m_aWrappedURIResolver;
  }

  @Nullable
  protected abstract Source internalResolve (final String sHref, final String sBase) throws TransformerException;

  /**
   * Resolve the URI by first trying the internal resolution, and if that returns <code>null</code>,
   * delegating to the wrapped URI resolver (if any).
   *
   * @param sHref
   *        The href attribute of the URI to resolve.
   * @param sBase
   *        The base URI in effect when the href attribute was encountered.
   * @return The resolved {@link Source}, or <code>null</code> if the URI could not be resolved.
   * @throws TransformerException
   *         If an error occurs during resolution.
   */
  @Nullable
  public final Source resolve (final String sHref, final String sBase) throws TransformerException
  {
    final Source aSource = internalResolve (sHref, sBase);
    if (aSource != null)
      return aSource;

    // Nothing found -> call wrapped resolver (if any)
    if (m_aWrappedURIResolver != null)
      return m_aWrappedURIResolver.resolve (sHref, sBase);

    // Nothing to resolve
    return null;
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).appendIfNotNull ("WrappedURIResolver", m_aWrappedURIResolver).getToString ();
  }
}
