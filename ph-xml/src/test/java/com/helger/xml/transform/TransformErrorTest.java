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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import javax.xml.transform.TransformerException;

import org.jspecify.annotations.NonNull;
import org.junit.Test;

import com.helger.diagnostics.error.IError;
import com.helger.diagnostics.error.level.EErrorLevel;
import com.helger.diagnostics.error.list.ErrorList;
import com.helger.unittest.support.TestHelper;
import com.helger.xml.transform.TransformError.TransformErrorBuilder;

/**
 * Test class for class {@link TransformError}.
 *
 * @author Philip Helger
 */
public final class TransformErrorTest
{
  @Test
  public void testListenerCreatesTransformErrors () throws TransformerException
  {
    final ErrorList aErrorList = new ErrorList ();
    final WrappedCollectingTransformErrorListener aListener = new WrappedCollectingTransformErrorListener (aErrorList);
    final TransformerException aWarnEx = new TransformerException ("warn");
    aListener.warning (aWarnEx);
    aListener.error (new TransformerException ("error"));
    aListener.fatalError (new TransformerException ("fatal"));
    assertEquals (3, aErrorList.size ());

    final IError aWarn = aErrorList.get (0);
    assertTrue (aWarn instanceof TransformError);
    assertSame (EErrorLevel.WARN, aWarn.getErrorLevel ());
    assertEquals (TransformError.ERROR_ID_TRANSFORMATION_WARNING, aWarn.getErrorID ());
    assertSame (aWarnEx, ((TransformError) aWarn).getLinkedTransformerException ());

    assertSame (EErrorLevel.ERROR, aErrorList.get (1).getErrorLevel ());
    assertEquals (TransformError.ERROR_ID_TRANSFORMATION_ERROR, aErrorList.get (1).getErrorID ());
    assertSame (EErrorLevel.FATAL_ERROR, aErrorList.get (2).getErrorLevel ());
    assertEquals (TransformError.ERROR_ID_TRANSFORMATION_FATAL_ERROR, aErrorList.get (2).getErrorID ());
  }

  @Test
  public void testCustomErrorID () throws TransformerException
  {
    final ErrorList aErrorList = new ErrorList ();
    new WrappedCollectingTransformErrorListener (aErrorList)
    {
      @Override
      protected String getErrorID (@NonNull final TransformerException ex, @NonNull final String sDefaultErrorID)
      {
        return "X" + ex.getMessage ();
      }
    }.warning (new TransformerException ("1"));
    assertEquals ("X1", aErrorList.getFirstOrNull ().getErrorID ());
  }

  @Test
  public void testBuilder ()
  {
    final TransformerException aEx = new TransformerException ("x");
    final TransformError aError = new TransformErrorBuilder ().errorLevel (EErrorLevel.WARN).linkedException (aEx).build ();
    assertSame (aEx, aError.getLinkedTransformerException ());
    assertNull (aError.getErrorID ());
    TestHelper.testDefaultImplementationWithEqualContentObject (aError,
                                                               new TransformErrorBuilder ()
                                                                             .errorLevel (EErrorLevel.WARN)
                                                                             .linkedException (aEx)
                                                                             .build ());
  }

  @Test (expected = IllegalStateException.class)
  public void testBuilderWithoutTransformerException ()
  {
    new TransformErrorBuilder ().linkedException (new IllegalStateException ("x")).build ();
  }
}
