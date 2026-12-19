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
package com.helger.http.security;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.debug.GlobalDebug;
import com.helger.base.tostring.ToStringGenerator;

/**
 * Implementation of HostnameVerifier always returning <code>true</code>.
 *
 * @author Philip Helger
 */
@Immutable
public class HostnameVerifierVerifyAll implements HostnameVerifier
{
  private static final Logger LOGGER = LoggerFactory.getLogger (HostnameVerifierVerifyAll.class);

  private final boolean m_bDebug;

  /**
   * Constructor using the current debug mode from {@link GlobalDebug}.
   */
  public HostnameVerifierVerifyAll ()
  {
    this (GlobalDebug.isDebugMode ());
  }

  /**
   * Constructor with explicit debug flag.
   *
   * @param bDebug
   *        <code>true</code> to enable debug logging, <code>false</code> to disable it.
   */
  public HostnameVerifierVerifyAll (final boolean bDebug)
  {
    m_bDebug = bDebug;
  }

  /**
   * @return The debug flag as passed in the constructor.
   */
  public boolean isDebug ()
  {
    return m_bDebug;
  }

  /**
   * {@inheritDoc} This implementation accepts all hostnames.
   *
   * @param sURLHostname
   *        The hostname to verify. May not be <code>null</code>.
   * @param aSession
   *        The SSL session used on the connection. May not be <code>null</code>.
   * @return Always <code>true</code>.
   */
  public boolean verify (final String sURLHostname, final SSLSession aSession)
  {
    if (m_bDebug)
      LOGGER.info ("Hostname '" + sURLHostname + "' is accepted by default in SSL session " + aSession + "!");
    return true;
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Debug", m_bDebug).getToString ();
  }
}
