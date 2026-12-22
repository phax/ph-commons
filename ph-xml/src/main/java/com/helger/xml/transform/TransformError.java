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

import java.time.LocalDateTime;

import javax.xml.transform.ErrorListener;
import javax.xml.transform.TransformerException;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.location.ILocation;
import com.helger.diagnostics.error.AbstractSingleErrorBuilder;
import com.helger.diagnostics.error.SingleError;
import com.helger.diagnostics.error.level.IErrorLevel;
import com.helger.diagnostics.error.text.IHasErrorText;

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
   * Constructor
   *
   * @param aErrorDT
   *        Error date time. May be <code>null</code>.
   * @param aErrorLevel
   *        Error level. May not be <code>null</code>.
   * @param sErrorID
   *        Error ID. May be <code>null</code>.
   * @param sErrorFieldName
   *        Error field name. May be <code>null</code>.
   * @param aErrorLocation
   *        Error location. May be <code>null</code>.
   * @param aErrorText
   *        Error text. May be <code>null</code>.
   * @param aLinkedException
   *        The exception reported by the XSLT processor. May not be <code>null</code>.
   */
  public TransformError (@Nullable final LocalDateTime aErrorDT,
                         @NonNull final IErrorLevel aErrorLevel,
                         @Nullable final String sErrorID,
                         @Nullable final String sErrorFieldName,
                         @Nullable final ILocation aErrorLocation,
                         @Nullable final IHasErrorText aErrorText,
                         @NonNull final TransformerException aLinkedException)
  {
    super (aErrorDT,
           aErrorLevel,
           sErrorID,
           sErrorFieldName,
           aErrorLocation,
           aErrorText,
           ValueEnforcer.notNull (aLinkedException, "LinkedException"));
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
      if (!(m_aLinkedException instanceof final TransformerException aTransformerEx))
        throw new IllegalStateException ("The linked exception must be a TransformerException");

      return new TransformError (m_aErrorDT,
                                 m_aErrorLevel,
                                 m_sErrorID,
                                 m_sErrorFieldName,
                                 m_aErrorLocation,
                                 m_aErrorText,
                                 aTransformerEx);
    }
  }
}
