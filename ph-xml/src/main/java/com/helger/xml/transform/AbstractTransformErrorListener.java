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
import com.helger.base.location.ILocation;
import com.helger.base.location.SimpleLocation;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.diagnostics.error.IError;
import com.helger.diagnostics.error.level.EErrorLevel;
import com.helger.diagnostics.error.level.IErrorLevel;
import com.helger.text.IMultilingualText;

/**
 * Abstract implementation of a transformation {@link ErrorListener}. All reported problems are
 * {@link TransformError} objects.
 *
 * @author Philip Helger
 */
@Immutable
public abstract class AbstractTransformErrorListener implements ITransformErrorListener
{
  protected AbstractTransformErrorListener ()
  {}

  /**
   * Get the error ID to be used for the provided exception. Override this method to use a more
   * specific error ID, e.g. an error code of the XSLT processor.
   *
   * @param ex
   *        The exception reported by the XSLT processor. Never <code>null</code>.
   * @param sDefaultErrorID
   *        The default error ID depending on the error level, as in
   *        {@link TransformError#ERROR_ID_TRANSFORMATION_WARNING},
   *        {@link TransformError#ERROR_ID_TRANSFORMATION_ERROR} or
   *        {@link TransformError#ERROR_ID_TRANSFORMATION_FATAL_ERROR}. Never <code>null</code>.
   * @return The error ID to use. May be <code>null</code>. The default implementation returns
   *         the default error ID.
   * @since 12.9.5
   */
  @Nullable
  protected String getErrorID (@NonNull final TransformerException ex, @NonNull final String sDefaultErrorID)
  {
    return sDefaultErrorID;
  }

  @NonNull
  private IError _buildError (@NonNull final TransformerException ex,
                              @NonNull final IErrorLevel aErrorLevel,
                              @NonNull final String sDefaultErrorID,
                              @NonNull final IMultilingualText aErrorMsg)
  {
    ValueEnforcer.notNull (ex, "Exception");

    final ILocation aLocation = SimpleLocation.create (ex.getLocator ());
    return new TransformError.TransformErrorBuilder ().errorLevel (aErrorLevel)
                                                      .errorID (getErrorID (ex, sDefaultErrorID))
                                                      .errorLocation (aLocation)
                                                      .errorText (aErrorMsg)
                                                      .linkedException (ex)
                                                      .build ();
  }

  /**
   * Handle the passed resource error.
   *
   * @param aResError
   *        The resource error to be handled. Never <code>null</code>.
   */
  protected abstract void internalLog (@NonNull final IError aResError);

  /** {@inheritDoc} */
  public final void warning (@NonNull final TransformerException ex) throws TransformerException
  {
    internalLog (_buildError (ex,
                              EErrorLevel.WARN,
                              TransformError.ERROR_ID_TRANSFORMATION_WARNING,
                              EXMLTransformTexts.TRANSFORMATION_WARNING.getAsMLT ()));
  }

  /** {@inheritDoc} */
  public final void error (@NonNull final TransformerException ex) throws TransformerException
  {
    internalLog (_buildError (ex,
                              EErrorLevel.ERROR,
                              TransformError.ERROR_ID_TRANSFORMATION_ERROR,
                              EXMLTransformTexts.TRANSFORMATION_ERROR.getAsMLT ()));
  }

  /** {@inheritDoc} */
  public final void fatalError (@NonNull final TransformerException ex) throws TransformerException
  {
    internalLog (_buildError (ex,
                              EErrorLevel.FATAL_ERROR,
                              TransformError.ERROR_ID_TRANSFORMATION_FATAL_ERROR,
                              EXMLTransformTexts.TRANSFORMATION_FATAL_ERROR.getAsMLT ()));
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).getToString ();
  }
}
