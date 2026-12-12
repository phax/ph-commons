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
package com.helger.base.version;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

/**
 * Test class for class {@link BuildVersionInfo}.
 *
 * @author Philip Helger
 */
public final class BuildVersionInfoTest
{
  @Test
  public void testReadExisting ()
  {
    final BuildVersionInfo aInfo = BuildVersionInfo.readFromClassPath (BuildVersionInfoTest.class,
                                                                       "ph-commons-version.properties");
    assertNotEquals (BuildVersionInfo.UNDEFINED, aInfo.getVersion ());
    assertFalse (aInfo.getVersion ().contains ("${"));
    assertNotEquals (BuildVersionInfo.UNDEFINED, aInfo.getTimestamp ());
    assertFalse (aInfo.getTimestamp ().contains ("${"));
  }

  @Test
  public void testReadMissing ()
  {
    final BuildVersionInfo aInfo = BuildVersionInfo.readFromClassPath (BuildVersionInfoTest.class,
                                                                       "does-not-exist-version.properties");
    assertEquals (BuildVersionInfo.UNDEFINED, aInfo.getVersion ());
    assertEquals (BuildVersionInfo.UNDEFINED, aInfo.getTimestamp ());
  }
}
