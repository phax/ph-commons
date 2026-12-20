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
package com.helger.annotation.style;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

/**
 * Test class for class {@link IsSPIInterface}.
 *
 * @author Philip Helger
 */
public final class IsSPIInterfaceTest
{
  @IsSPIInterface
  private interface IDefaultSPI
  {}

  @IsSPIInterface (threadSafety = ESPIThreadSafety.REQUIRED)
  private interface IThreadSafeSPI
  {}

  @IsSPIInterface (threadSafety = ESPIThreadSafety.NOT_REQUIRED)
  private interface INotThreadSafeSPI
  {}

  @Test
  public void testThreadSafety ()
  {
    final IsSPIInterface aDefault = IDefaultSPI.class.getAnnotation (IsSPIInterface.class);
    assertNotNull (aDefault);
    assertEquals (ESPIThreadSafety.UNSPECIFIED, aDefault.threadSafety ());
    assertEquals ("", aDefault.value ());

    assertEquals (ESPIThreadSafety.REQUIRED, IThreadSafeSPI.class.getAnnotation (IsSPIInterface.class).threadSafety ());
    assertEquals (ESPIThreadSafety.NOT_REQUIRED,
                  INotThreadSafeSPI.class.getAnnotation (IsSPIInterface.class).threadSafety ());
  }
}
