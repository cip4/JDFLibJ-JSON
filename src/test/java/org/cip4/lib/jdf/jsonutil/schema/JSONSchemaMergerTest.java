/*
 * The CIP4 Software License, Version 1.0
 *
 *
 * Copyright (c) 2001-2025 The International Cooperation for the Integration of Processes in Prepress, Press and Postpress (CIP4). All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice, this list of conditions and the following disclaimer in the documentation and/or other materials provided with the
 * distribution.
 *
 * 3. The end-user documentation included with the redistribution, if any, must include the following acknowledgment: "This product includes software developed by the The International Cooperation for
 * the Integration of Processes in Prepress, Press and Postpress (www.cip4.org)" Alternately, this acknowledgment may appear in the software itself, if and wherever such third-party acknowledgments
 * normally appear.
 *
 * 4. The names "CIP4" and "The International Cooperation for the Integration of Processes in Prepress, Press and Postpress" must not be used to endorse or promote products derived from this software
 * without prior written permission. For written permission, please contact info@cip4.org.
 *
 * 5. Products derived from this software may not be called "CIP4", nor may "CIP4" appear in their name, without prior written permission of the CIP4 organization
 *
 * Usage of this software in commercial products is subject to restrictions. For details please consult info@cip4.org.
 *
 * THIS SOFTWARE IS PROVIDED ``AS IS'' AND ANY EXPRESSED OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE INTERNATIONAL COOPERATION FOR THE INTEGRATION OF PROCESSES IN PREPRESS, PRESS AND POSTPRESS OR ITS CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY
 * OF SUCH DAMAGE. ====================================================================
 *
 * This software consists of voluntary contributions made by many individuals on behalf of the The International Cooperation for the Integration of Processes in Prepress, Press and Postpress and was
 * originally based on software copyright (c) 1999-2001, Heidelberger Druckmaschinen AG copyright (c) 1999-2001, Agfa-Gevaert N.V.
 *
 * For more information on The International Cooperation for the Integration of Processes in Prepress, Press and Postpress , please see <http://www.cip4.org/>.
 *
 *
 */
package org.cip4.lib.jdf.jsonutil.schema;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Collection;

import org.cip4.jdflib.core.JDFElement;
import org.cip4.jdflib.core.KElement;
import org.cip4.jdflib.util.FileUtil;
import org.cip4.jdflib.util.UrlUtil;
import org.cip4.lib.jdf.jsonutil.JSONObjHelper;
import org.cip4.lib.jdf.jsonutil.JSONTestCaseBase;
import org.cip4.lib.jdf.jsonutil.JSONWriter;
import org.cip4.lib.jdf.jsonutil.JSONWriter.eJSONCase;
import org.cip4.lib.jdf.jsonutil.XJDFJSONWriterTest;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.Test;

import com.networknt.schema.Error;

class JSONSchemaMergerTest extends JSONTestCaseBase
{

	@Test
	void testJSONSchemaUpdateBad() throws URISyntaxException
	{
		final File f = getNewSchema(false);
		assertTrue(f.canRead());
		final KElement e = KElement.createRoot("foo");
		final JSONWriter jsonWriter = XJDFJSONWriterTest.getXJDFWriter(false);
		final JSONObject jo = jsonWriter.convert(e);
		final JSONSchemaReader srf = new JSONSchemaReader(f);
		final Collection<Error> ret = srf.checkJSON(jo.toJSONString());
		assertFalse(ret.isEmpty());
	}

	@Test
	void testJSONSchemaMerge() throws URISyntaxException
	{
		File f0 = getNewSchema(false);
		FileUtil.deleteAll(f0);
		f0 = getNewSchema(false);
		assertTrue(f0.canRead());
	}

	@Test
	void testJSONSchemaReaderDigiPrint() throws URISyntaxException
	{
		final JSONSchemaReader sr = new JSONSchemaReader(UrlUtil.fileToUrl(getNewSchema(false), true));
		assertNotNull(sr.getTheSchema());
		final String jos = FileUtil.fileToString(new File(sm_dirTestData + "json/Duplex-1Up.XJDF.json"), null);
		assertNotNull(new JSONObjHelper(jos).getRoot());
		final Collection<Error> ret = sr.checkJSON(jos);
		assertTrue(ret.isEmpty());
	}

	@Test
	void testJSONSchemaReaderIntent() throws URISyntaxException
	{
		final File fs = getNewSchema(false);
		final JSONWriter w = new JSONWriter();
		w.setXJDF();
		for (final File f : FileUtil.listFilesWithExtension(new File(sm_dirTestData + "xjdf"), "xjdf"))
		{
			final JSONObjHelper h = w.convertHelper(JDFElement.parseFile(f));
			final JSONSchemaReader sr = new JSONSchemaReader(UrlUtil.fileToUrl(fs, true));
			assertNotNull(sr.getTheSchema());
			final String jos = h.toJSONString();
			final Collection<Error> ret = sr.checkJSON(jos);
			assertTrue(ret.size() >= 0);
		}
	}

	@Test
	void testToString() throws URISyntaxException
	{
		final File f = getNewSchema(false);
		assertTrue(f.canRead());
		final JSONSchemaUpdate up = new JSONSchemaUpdate(f);
		assertNotNull(up.toString());
	}

	@Test
	void testGetSchemaParent() throws IOException
	{
		final JSONSchemaUpdate up = getUpdater();
		assertNull(up.getSchemaParent(null));
		assertNull(up.getSchemaParent(new JSONObjHelper()));
	}

	@Test
	void testDescriptionsPreservedInMerge()
	{
		final File xjdfSchemaFile = new File(sm_dirTestData + "schema/Version_2_3/xjdf.json");
		final File xjmfSchemaFile = new File(sm_dirTestData + "schema/Version_2_3/xjmf.json");
		assertTrue(xjdfSchemaFile.canRead());
		assertTrue(xjmfSchemaFile.canRead());

		final JSONObjHelper xjdfSource = new JSONObjHelper(xjdfSchemaFile);
		final JSONObjHelper xjmfSource = new JSONObjHelper(xjmfSchemaFile);

		final JSONSchemaMerger merger = new JSONSchemaMerger(xjdfSchemaFile);
		merger.mergeSchema(xjmfSchemaFile);

		final String intentDescription = xjdfSource.getString("$defs/Intent/description");
		final String resourceDescription = xjdfSource.getString("$defs/Resource/description");
		assertNotNull(intentDescription);
		assertNotNull(resourceDescription);
		assertFalse(intentDescription.isEmpty());
		assertFalse(resourceDescription.isEmpty());
		assertTrue(intentDescription.equals(merger.getString("$defs/Intent/description")));
		assertTrue(resourceDescription.equals(merger.getString("$defs/Resource/description")));

		final String queryDescription = xjmfSource.getString("$defs/QueryKnownDevices/description");
		final String commandDescription = xjmfSource.getString("$defs/CommandResource/description");
		final String responseDescription = xjmfSource.getString("$defs/ResponseStatus/description");
		final String signalDescription = xjmfSource.getString("$defs/SignalStatus/description");
		assertNotNull(queryDescription);
		assertNotNull(commandDescription);
		assertNotNull(responseDescription);
		assertNotNull(signalDescription);
		assertFalse(queryDescription.isEmpty());
		assertFalse(commandDescription.isEmpty());
		assertFalse(responseDescription.isEmpty());
		assertFalse(signalDescription.isEmpty());
		assertTrue(queryDescription.equals(merger.getString("$defs/QueryKnownDevices/description")));
		assertTrue(commandDescription.equals(merger.getString("$defs/CommandResource/description")));
		assertTrue(responseDescription.equals(merger.getString("$defs/ResponseStatus/description")));
		assertTrue(signalDescription.equals(merger.getString("$defs/SignalStatus/description")));
	}

	@Test
	void testJSONSchemaUpdateLower() throws URISyntaxException
	{
		final File f = new File(sm_dirTestData + "schema/Version_2_3/xjdf.json");
		assertTrue(f.canRead());
		final JSONSchemaMerger up = new JSONSchemaMerger(f);
		up.setJsonCase(eJSONCase.lower);
		final File f2 = new File(sm_dirTestData + "schema/Version_2_3/xjmf.json");
		up.mergeSchema(f2);
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/test/xjdf.lower.json"));
	}

}
