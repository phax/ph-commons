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
package com.helger.typeconvert.impl;

import static org.junit.Assert.assertEquals;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Test;

import com.helger.base.numeric.mutable.MutableInt;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;

/**
 * Test class for class {@link TypeConverterRuleFixedSourceAnyDestination}.
 *
 * @author Philip Helger
 */
public final class TypeConverterRuleFixedSourceAnyDestinationTest
{
  @Test
  public void testConcurrentConversionToDifferentDestinations () throws InterruptedException
  {
    final int nThreads = 8;
    final int nIterations = 5_000;
    final AtomicInteger aErrors = new AtomicInteger (0);
    final ICommonsList <Thread> aThreads = new CommonsArrayList <> ();
    for (int i = 0; i < nThreads; ++i)
    {
      // Half of the threads convert to Long, the other half to String
      final boolean bToLong = (i % 2) == 0;
      aThreads.add (new Thread ( () -> {
        for (int j = 0; j < nIterations; ++j)
        {
          final MutableInt aSrc = new MutableInt (j);
          final Object aResult = bToLong ? TypeConverter.convert (aSrc, Long.class) : TypeConverter.convert (aSrc,
                                                                                                            String.class);
          final Object aExpected = bToLong ? (Object) Long.valueOf (j) : Integer.toString (j);
          if (!aExpected.equals (aResult))
            aErrors.incrementAndGet ();
        }
      }));
    }
    for (final Thread aThread : aThreads)
      aThread.start ();
    for (final Thread aThread : aThreads)
      aThread.join ();
    assertEquals (0, aErrors.get ());
  }
}
