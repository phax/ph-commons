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
package com.helger.xml.ls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;

import javax.xml.XMLConstants;

import org.apache.felix.framework.FrameworkFactory;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleException;
import org.osgi.framework.launch.Framework;
import org.w3c.dom.ls.LSInput;
import org.w3c.dom.ls.LSResourceResolver;

import com.helger.base.io.iface.IHasInputStream;
import com.helger.base.io.stream.StreamHelper;
import com.helger.io.resource.IReadableResource;
import com.helger.io.resource.URLResource;
import com.helger.io.resource.inmemory.ReadableResourceString;
import com.helger.xml.schema.XMLSchemaCache;

/**
 * Test class for class {@link SimpleLSResourceResolver}.
 *
 * @author Philip Helger
 */
public final class SimpleLSResourceResolverTest
{
  @Rule
  public final TemporaryFolder m_aTempFolder = new TemporaryFolder ();

  @Test
  public void testOSGIBundle () throws BundleException
  {
    LSInput aRes;

    // Initialising Apache Felix as OSGI container is required to get the
    // "bundle" URL protocol installed correctly
    // Otherwise the first call would end up as a "file" resource ;-)
    final Framework aOSGI = new FrameworkFactory ().newFramework (new HashMap <> ());
    aOSGI.start ();
    try
    {
      // Bundle 0 is the org.apache.felix.framework bundle
      final Bundle b = aOSGI.getBundleContext ().getBundle (0);
      assertNotNull (b);
      assertEquals (Bundle.ACTIVE, b.getState ());

      // No leading slash is important as the ClassLoader is used!
      assertNotNull (b.getResource ("org/apache/felix/framework/util/Util.class"));

      final LSResourceResolver aRR = new SimpleLSResourceResolver ();

      // No class loader
      aRes = aRR.resolveResource (XMLConstants.W3C_XML_SCHEMA_NS_URI,
                                  null,
                                  null,
                                  "../Felix.class",
                                  "bundle://0.0:1/org/apache/felix/framework/util/Util.class");
      assertTrue (aRes instanceof ResourceLSInput);
      final IHasInputStream aISP = ((ResourceLSInput) aRes).getInputStreamProvider ();
      assertTrue (aISP instanceof URLResource);
      // Path maybe a "jar:file:" resource
      assertTrue (((URLResource) aISP).getPath ().endsWith ("org/apache/felix/framework/Felix.class"));
    }
    finally
    {
      aOSGI.stop ();
    }
  }

  @Test
  public void testRemoteSchemeBlocked () throws IOException
  {
    final SimpleLSResourceResolver aRR = new SimpleLSResourceResolver ();
    assertTrue (aRR.getAllAllowedRemoteSchemes ().isEmpty ());

    // Port 1 is never listening - the test must not even try to connect
    final LSInput aRes = aRR.resolveResource (XMLConstants.W3C_XML_SCHEMA_NS_URI,
                                              "urn:example",
                                              null,
                                              "http://127.0.0.1:1/evil.xsd",
                                              null);
    /*
     * Must not be null: a SchemaFactory that does not restrict "accessExternalSchema" itself treats
     * null as "not handled" and opens the system ID. An empty byte stream ends the resolution -
     * note that an LSInput with an empty string data only is treated like "no content at all" by
     * Xerces, which then opens the system ID as well.
     */
    assertNotNull (aRes);
    assertNotNull (aRes.getByteStream ());
    assertEquals (-1, aRes.getByteStream ().read ());
  }

  @Test
  public void testRemoteSchemeAllowed ()
  {
    final SimpleLSResourceResolver aRR = new SimpleLSResourceResolver ();
    aRR.setAllowedRemoteSchemes ("http");
    assertTrue (aRR.getAllAllowedRemoteSchemes ().contains ("http"));

    final LSInput aRes = aRR.resolveResource (XMLConstants.W3C_XML_SCHEMA_NS_URI,
                                              "urn:example",
                                              null,
                                              "http://127.0.0.1:1/evil.xsd",
                                              null);
    // Resolved as a regular URL resource - it is not read here, so no connection is opened
    assertTrue (aRes instanceof ResourceLSInput);
    assertTrue (((ResourceLSInput) aRes).getInputStreamProvider () instanceof URLResource);
  }

  @Test
  public void testExternalDtdNotLoadedByDefault () throws IOException
  {
    final File aDTD = m_aTempFolder.newFile ("broken.dtd");
    Files.writeString (aDTD.toPath (), "THIS IS NOT A DTD <<<", StandardCharsets.UTF_8);

    final SimpleLSResourceResolver aRR = new SimpleLSResourceResolver ();
    assertFalse (aRR.isLoadExternalDtds ());

    // An empty DTD instead of the file
    LSInput aRes = aRR.resolveResource (XMLConstants.XML_DTD_NS_URI, null, null, aDTD.toURI ().toString (), null);
    assertNotNull (aRes);
    assertNotNull (aRes.getByteStream ());
    assertEquals (-1, aRes.getByteStream ().read ());

    // Explicitly enabled - the file is resolved
    aRR.setLoadExternalDtds (true);
    assertTrue (aRR.isLoadExternalDtds ());
    aRes = aRR.resolveResource (XMLConstants.XML_DTD_NS_URI, null, null, aDTD.toURI ().toString (), null);
    assertTrue (aRes instanceof ResourceLSInput);
    assertTrue (StreamHelper.getAllBytesAsString (aRes.getByteStream (), StandardCharsets.UTF_8).startsWith ("THIS IS"));
  }

  @Test
  public void testExternalDtdInXMLSchema () throws IOException
  {
    // A broken local DTD - it only harms if it is loaded
    final File aDTD = m_aTempFolder.newFile ("broken.dtd");
    Files.writeString (aDTD.toPath (), "THIS IS NOT A DTD <<<", StandardCharsets.UTF_8);
    final IReadableResource aXSD = new ReadableResourceString ("doctype.xsd",
                                                               "<!DOCTYPE xs:schema SYSTEM \"" +
                                                                              aDTD.toURI ().toString () +
                                                                              "\">" +
                                                                              "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'>" +
                                                                              "<xs:element name='root' type='xs:string' />" +
                                                                              "</xs:schema>",
                                                               StandardCharsets.UTF_8);

    // Default: the DTD is not loaded
    assertNotNull (new XMLSchemaCache (new SimpleLSResourceResolver ()).getSchema (aXSD));

    // Explicitly enabled: the broken DTD is loaded and the XML Schema cannot be read
    try
    {
      new XMLSchemaCache (new SimpleLSResourceResolver ().setLoadExternalDtds (true)).getSchema (aXSD);
      fail ();
    }
    catch (final IllegalArgumentException ex)
    {
      // expected - failed to parse
    }
  }
}
