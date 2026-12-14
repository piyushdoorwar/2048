#!/usr/bin/env python3
"""Tests for check_apk.py (NF-01, NF-02, NF-04, NF-05). Run: python3 scripts/test_check_apk.py"""
import os
import sys
import tempfile
import unittest
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import check_apk  # noqa: E402


class CheckApkTest(unittest.TestCase):
    def test_NF01_only_the_private_receiver_permission_is_allowed(self):
        out = ("package: com.piyushdoorwar.twofold\n"
               "uses-permission: name='com.piyushdoorwar.twofold.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION'\n")
        self.assertEqual([], check_apk.permissions_problems(check_apk.parse_permissions(out)))
        out += "uses-permission: name='android.permission.INTERNET'\n"
        self.assertEqual(['unexpected permission android.permission.INTERNET'],
                         check_apk.permissions_problems(check_apk.parse_permissions(out)))

    def test_NF01_sdk_23_permissions_are_caught(self):
        out = "uses-permission-sdk-23: name='android.permission.VIBRATE'\n"
        self.assertEqual(1, len(check_apk.permissions_problems(check_apk.parse_permissions(out))))

    def test_NF04_target_sdk_must_be_36_or_more(self):
        self.assertEqual([], check_apk.target_sdk_problems(check_apk.parse_target_sdk("targetSdkVersion:'37'")))
        self.assertEqual(1, len(check_apk.target_sdk_problems(check_apk.parse_target_sdk("targetSdkVersion:'35'"))))
        self.assertEqual(['target SDK not found'], check_apk.target_sdk_problems(None))

    def _bundle(self, dex_bytes):
        fd, path = tempfile.mkstemp(suffix='.aab')
        os.close(fd)
        with zipfile.ZipFile(path, 'w') as zf:
            zf.writestr('base/dex/classes.dex', dex_bytes)
        self.addCleanup(os.remove, path)
        return path

    def test_NF02_webview_references_fail(self):
        self.assertEqual([], check_apk.dex_problems(self._bundle(b'dex\nLandroidx/core/View;')))
        self.assertEqual(1, len(check_apk.dex_problems(self._bundle(b'dex Landroid/webkit/WebView; x'))))

    def test_NF05_size_limit(self):
        path = self._bundle(b'dex')
        self.assertEqual([], check_apk.size_problems(path))
        with open(path, 'ab') as f:
            f.write(b'\0' * check_apk.MAX_AAB_BYTES)
        self.assertEqual(1, len(check_apk.size_problems(path)))


if __name__ == '__main__':
    unittest.main()
