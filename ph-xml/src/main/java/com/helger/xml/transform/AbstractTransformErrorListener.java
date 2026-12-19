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

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.location.ILocation;
import com.helger.base.location.SimpleLocation;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.diagnostics.error.IError;
import com.helger.diagnostics.error.SingleError;
import com.helger.diagnostics.error.level.EErrorLevel;
import com.helger.diagnostics.error.level.IErrorLevel;
import com.helger.text.IMultilingualText;

/**
 * Abstract implementation of a transformation {@link ErrorListener}.
 *
 * @author Philip Helger
 */
@Immutable
public abstract class AbstractTransformErrorListener implements ITransformErrorListener
{
  protected AbstractTransformErrorListener ()
  {}

  @NonNull
  private static IError _buildError (@NonNull final TransformerException ex,
                                     @NonNull final IErrorLevel aErrorLevel,
                                     @NonNull final IMultilingualText aErrorMsg)
  {
    ValueEnforcer.notNull (ex, "Exception");

    final ILocation aLocation = SimpleLocation.create (ex.getLocator ());
    return SingleError.builder ()
                      .errorLevel (aErrorLevel)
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
    internalLog (_buildError (ex, EErrorLevel.WARN, EXMLTransformTexts.TRANSFORMATION_WARNING.getAsMLT ()));
  }

  /** {@inheritDoc} */
  public final void error (@NonNull final TransformerException ex) throws TransformerException
  {
    internalLog (_buildError (ex, EErrorLevel.ERROR, EXMLTransformTexts.TRANSFORMATION_ERROR.getAsMLT ()));
  }

  /** {@inheritDoc} */
  public final void fatalError (@NonNull final TransformerException ex) throws TransformerException
  {
    internalLog (_buildError (ex, EErrorLevel.FATAL_ERROR, EXMLTransformTexts.TRANSFORMATION_FATAL_ERROR.getAsMLT ()));
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).getToString ();
  }
}
