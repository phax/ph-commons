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
package com.helger.jaxb.adapter;

import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.function.Function;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.GuardedBy;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.style.UsedInGeneratedCode;
import com.helger.base.concurrent.SimpleReadWriteLock;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.datetime.web.PDTWebDateHelper;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;

/**
 * XML Adapter between OffsetTime and String. Use it in your binding file like this:<br>
 * <code>&lt;xjc:javaType name="java.time.OffsetTime" xmlType="xsd:time" adapter="com.helger.jaxb.adapter.AdapterOffsetTime" /&gt;</code>
 *
 * @author Philip Helger
 * @since 10.0.0
 */
@UsedInGeneratedCode
@ThreadSafe
public class AdapterOffsetTime extends XmlAdapter <String, OffsetTime>
{
  private static final Logger LOGGER = LoggerFactory.getLogger (AdapterOffsetTime.class);

  private static final SimpleReadWriteLock RW_LOCK = new SimpleReadWriteLock ();
  @GuardedBy ("RW_LOCK")
  private static Function <LocalTime, ZoneOffset> s_aZOSupplier = x -> ZoneOffset.UTC;

  /**
   * @return The current fallback zone offset supplier used when no zone offset is present in the
   *         parsed time string. Never <code>null</code>.
   */
  @NonNull
  public static Function <LocalTime, ZoneOffset> getFallbackZoneOffsetSupplier ()
  {
    return RW_LOCK.readLockedGet (() -> s_aZOSupplier);
  }

  /**
   * Set the fallback zone offset supplier to be used when no zone offset is present in the parsed
   * time string.
   *
   * @param aZOSupplier
   *        The supplier to use. May not be <code>null</code>.
   */
  public static void setFallbackZoneOffsetSupplier (@NonNull final Function <LocalTime, ZoneOffset> aZOSupplier)
  {
    ValueEnforcer.notNull (aZOSupplier, "ZoneOffsetSupplier");
    RW_LOCK.writeLocked (() -> s_aZOSupplier = aZOSupplier);
  }

  @Override
  public OffsetTime unmarshal (@Nullable final String sValue)
  {
    if (sValue == null)
      return null;

    final String sTrimmed = sValue.trim ();
    OffsetTime ret = PDTWebDateHelper.getOffsetTimeFromXSD (sTrimmed);
    if (ret == null)
    {
      // OffsetTime is only possible if a zone offset is present.
      // Check if this would be a valid LocalTime and use UTC as fallback
      final LocalTime aLT = PDTWebDateHelper.getLocalTimeFromXSD (sTrimmed);
      if (aLT != null)
        ret = OffsetTime.of (aLT, getFallbackZoneOffsetSupplier ().apply (aLT));
      else
        LOGGER.warn ("Failed to parse '" + sValue + "' to an OffsetTime");
    }
    return ret;
  }

  @Override
  public String marshal (@Nullable final OffsetTime aValue)
  {
    return PDTWebDateHelper.getAsStringXSD (aValue);
  }
}
