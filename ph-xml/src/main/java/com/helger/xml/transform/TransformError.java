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

import javax.xml.transform.ErrorListener;
import javax.xml.transform.TransformerException;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.diagnostics.error.AbstractSingleErrorBuilder;
import com.helger.diagnostics.error.SingleError;

/**
 * A special {@link SingleError} that was reported by an XSLT processor via an {@link ErrorListener}
 * (see {@link AbstractTransformErrorListener}). It always has a linked
 * {@link TransformerException}. Use <code>instanceof TransformError</code> to tell the diagnostics
 * of the XSLT processor apart from other errors, without evaluating the error text.
 *
 * @author Philip Helger
 * @since 12.9.5
 */
@Immutable
public class TransformError extends SingleError
{
  /**
   * The default error ID of a warning reported via
   * {@link ErrorListener#warning(TransformerException)}
   */
  public static final String ERROR_ID_TRANSFORMATION_WARNING = "transformation-warning";
  /**
   * The default error ID of an error reported via {@link ErrorListener#error(TransformerException)}
   */
  public static final String ERROR_ID_TRANSFORMATION_ERROR = "transformation-error";
  /**
   * The default error ID of a fatal error reported via
   * {@link ErrorListener#fatalError(TransformerException)}
   */
  public static final String ERROR_ID_TRANSFORMATION_FATAL_ERROR = "transformation-fatal-error";

  /**
   * Constructor for the builder only.
   *
   * @param aBuilder
   *        The builder to take the data from. May not be <code>null</code>. Its linked exception
   *        must be a {@link TransformerException}.
   */
  protected TransformError (@NonNull final TransformErrorBuilder aBuilder)
  {
    super (aBuilder);
    ValueEnforcer.isTrue (getLinkedException () instanceof TransformerException,
                          "The linked exception must be a TransformerException");
  }

  /**
   * @return The exception reported by the XSLT processor. Never <code>null</code>.
   */
  @NonNull
  public TransformerException getLinkedTransformerException ()
  {
    return (TransformerException) getLinkedException ();
  }

  /**
   * Builder for {@link TransformError} objects. The linked exception must be a
   * {@link TransformerException}.
   *
   * @author Philip Helger
   */
  public static class TransformErrorBuilder extends AbstractSingleErrorBuilder <TransformError, TransformErrorBuilder>
  {
    public TransformErrorBuilder ()
    {}

    @NonNull
    public final TransformErrorBuilder linkedException (@Nullable final TransformerException aLinkedException)
    {
      return super.linkedException (aLinkedException);
    }

    @NonNull
    public TransformError build ()
    {
      if (!(m_aLinkedException instanceof TransformerException))
        throw new IllegalStateException ("The linked exception must be a TransformerException");

      return new TransformError (this);
    }
  }
}
