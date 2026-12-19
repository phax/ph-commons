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
package com.helger.base.codec.impl;

import java.awt.Image;
import java.awt.image.PixelGrabber;

import javax.imageio.ImageIO;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.codec.DecodeException;
import com.helger.base.codec.IByteArrayDecoder;
import com.helger.base.io.nonblocking.NonBlockingByteArrayInputStream;

/**
 * Decoder for Discrete Cosinus Transformation (DCT)
 *
 * @author Philip Helger
 */
@Immutable
public class DCTCodec implements IByteArrayDecoder
{
  private static final Logger LOGGER = LoggerFactory.getLogger (DCTCodec.class);

  /**
   * Constructor.
   */
  public DCTCodec ()
  {}

  /**
   * Decode the passed DCT encoded buffer.
   *
   * @param aEncodedBuffer
   *        The DCT encoded buffer to be decoded. May be <code>null</code>.
   * @param nOfs
   *        The offset in the buffer to start decoding from.
   * @param nLen
   *        The number of bytes to decode.
   * @return The decoded byte array or <code>null</code> if the input was <code>null</code>.
   */
  @ReturnsMutableCopy
  public byte @Nullable [] getDecoded (final byte @Nullable [] aEncodedBuffer,
                                       @Nonnegative final int nOfs,
                                       @Nonnegative final int nLen)
  {
    return getDecodedDCT (aEncodedBuffer, nOfs, nLen);
  }

  /**
   * Decode the passed DCT encoded buffer using static method.
   *
   * @param aEncodedBuffer
   *        The DCT encoded buffer to be decoded. May be <code>null</code>.
   * @param nOfs
   *        The offset in the buffer to start decoding from.
   * @param nLen
   *        The number of bytes to decode.
   * @return The decoded byte array or <code>null</code> if the input was <code>null</code>.
   */
  @ReturnsMutableCopy
  public static byte @Nullable [] getDecodedDCT (final byte @Nullable [] aEncodedBuffer,
                                                 @Nonnegative final int nOfs,
                                                 @Nonnegative final int nLen)
  {
    if (aEncodedBuffer == null)
      return null;

    Image aImg;
    try
    {
      aImg = ImageIO.read (new NonBlockingByteArrayInputStream (aEncodedBuffer, nOfs, nLen));
      if (aImg == null)
        throw new DecodeException ("Failed to read image");
      if (LOGGER.isDebugEnabled ())
        LOGGER.debug ("Read DCT encoded image with " + nLen + " bytes");
    }
    catch (final Exception ex)
    {
      throw new DecodeException ("Failed to read image", ex);
    }

    final int nWidth = aImg.getWidth (null);
    final int nHeight = aImg.getHeight (null);
    final int [] aPixels = new int [nWidth * nHeight];
    final PixelGrabber aGrabber = new PixelGrabber (aImg, 0, 0, nWidth, nHeight, aPixels, 0, nWidth);
    try
    {
      if (!aGrabber.grabPixels ())
        throw new DecodeException ("Failed to grab pixels!");
    }
    catch (final InterruptedException ex)
    {
      Thread.currentThread ().interrupt ();
      throw new DecodeException ("Interrupted while grabbing pixels", ex);
    }

    final byte [] ret = new byte [aPixels.length * 3];
    for (int i = 0; i < aPixels.length; ++i)
    {
      // Pixels are in the default ARGB colour model - extract R, G and B
      ret[i * 3] = (byte) ((aPixels[i] >> 16) & 0xff);
      ret[i * 3 + 1] = (byte) ((aPixels[i] >> 8) & 0xff);
      ret[i * 3 + 2] = (byte) (aPixels[i] & 0xff);
    }

    return ret;
  }
}
